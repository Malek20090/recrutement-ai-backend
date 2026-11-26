package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.EntretienDtos.EntretienResponse;
import com.stage.recrutementaibackend.dto.EntretienDtos.EntretienStatsDto;
import com.stage.recrutementaibackend.dto.EntretienDtos.EntretienUpsertRequest;
import com.stage.recrutementaibackend.dto.EntretienDtos.PageDto;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.entity.Entretien;
import com.stage.recrutementaibackend.entity.NotificationPriority;
import com.stage.recrutementaibackend.entity.NotificationType;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.EntretienRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class EntretienService {

    private final EntretienRepository entretienRepository;
    private final CandidatureRepository candidatureRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationService notificationService;
    private final SecurityAuditService securityAuditService;

    public EntretienService(
            EntretienRepository entretienRepository,
            CandidatureRepository candidatureRepository,
            UtilisateurRepository utilisateurRepository,
            NotificationService notificationService,
            SecurityAuditService securityAuditService
    ) {
        this.entretienRepository = entretienRepository;
        this.candidatureRepository = candidatureRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.notificationService = notificationService;
        this.securityAuditService = securityAuditService;
    }

    public PageDto<EntretienResponse> rechercher(
            String recherche,
            String statut,
            String type,
            String date,
            String tri,
            int page,
            int size
    ) {
        List<Entretien> tous = entretienRepository.findAll();
        String rechercheNorm = normaliser(recherche);

        List<Entretien> filtres = tous.stream()
                .filter(entretien -> {
                    if (rechercheNorm.isBlank()) {
                        return true;
                    }
                    Candidature candidature = entretien.getCandidature();
                    String nomCandidat = candidature.getCandidat() != null
                            ? (candidature.getCandidat().getPrenom() + " " + candidature.getCandidat().getNom())
                            : "";
                    String titreOffre = candidature.getOffre() != null ? candidature.getOffre().getTitre() : "";
                    return normaliser(nomCandidat).contains(rechercheNorm) || normaliser(titreOffre).contains(rechercheNorm);
                })
                .filter(entretien -> statut == null || statut.isBlank() || statut.equalsIgnoreCase(entretien.getStatut()))
                .filter(entretien -> type == null || type.isBlank() || type.equalsIgnoreCase(entretien.getType()))
                .filter(entretien -> date == null || date.isBlank() || date.equals(entretien.getDateEntretien()))
                .collect(Collectors.toList());

        trier(filtres, tri);

        long totalElements = filtres.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalElements / size));
        int pageSecurise = Math.min(Math.max(page, 0), Math.max(totalPages - 1, 0));
        int debut = Math.min(pageSecurise * size, filtres.size());
        int fin = Math.min(debut + size, filtres.size());

        List<EntretienResponse> contenu = filtres.subList(debut, fin).stream()
                .map(this::versReponse)
                .toList();

        return new PageDto<>(contenu, pageSecurise, size, totalElements, totalPages);
    }

    private void trier(List<Entretien> entretiens, String tri) {
        Comparator<Entretien> comparateur = switch (tri == null ? "" : tri) {
            case "anciennes" -> Comparator.comparing(this::cleDateTri);
            default -> Comparator.comparing(this::cleDateTri).reversed();
        };

        entretiens.sort(comparateur);
    }

    private String cleDateTri(Entretien entretien) {
        return (entretien.getDateEntretien() == null ? "" : entretien.getDateEntretien()) +
                " " + (entretien.getHeureDebut() == null ? "" : entretien.getHeureDebut());
    }

    public EntretienResponse getById(Long id) {
        return versReponse(trouver(id));
    }

    /**
     * Fonctionnalité ajoutée (fiche candidat recruteur, onglet Entretiens) :
     * tous les entretiens d'un candidat, toutes candidatures confondues,
     * triés du plus récent au plus ancien.
     */
    public List<EntretienResponse> getByCandidatId(Long candidatId) {
        return entretienRepository.findByCandidature_CandidatId(candidatId).stream()
                .sorted(Comparator.comparing(this::cleDateTri).reversed())
                .map(this::versReponse)
                .toList();
    }

    public EntretienStatsDto getStats() {
        List<Entretien> tous = entretienRepository.findAll();

        EntretienStatsDto stats = new EntretienStatsDto();
        stats.setTotal(tous.size());
        stats.setEntretiensAVenir(tous.stream().filter(e -> "A_VENIR".equalsIgnoreCase(e.getStatut())).count());
        stats.setTermines(tous.stream().filter(e -> "TERMINE".equalsIgnoreCase(e.getStatut())).count());
        stats.setAnnules(tous.stream().filter(e -> "ANNULE".equalsIgnoreCase(e.getStatut())).count());

        long realises = stats.getTermines() + stats.getAnnules();
        stats.setTauxParticipation(
                realises == 0 ? 0.0 : Math.round((stats.getTermines() * 1000.0) / realises) / 10.0
        );

        return stats;
    }

    public EntretienResponse creer(EntretienUpsertRequest request, Long utilisateurConnecteId) {
        Entretien entretien = new Entretien();
        appliquer(entretien, request, utilisateurConnecteId);
        Entretien enregistre = entretienRepository.save(entretien);
        notifierEntretienPlanifie(enregistre);
        securityAuditService.enregistrerAction(
                utilisateurConnecteId, "ENTRETIEN_CREE", "ENTRETIEN", enregistre.getId(), null
        );
        return versReponse(enregistre);
    }

    /**
     * PHASE 2 : prévient le candidat qu'un entretien vient d'être planifié
     * pour sa candidature.
     */
    private void notifierEntretienPlanifie(Entretien entretien) {
        Candidature candidature = entretien.getCandidature();

        if (candidature == null || candidature.getCandidat() == null) {
            return;
        }

        Long destinataireId = candidature.getCandidat().getUtilisateurId();

        if (destinataireId == null) {
            return;
        }

        String titreOffre = candidature.getOffre() != null ? candidature.getOffre().getTitre() : "votre candidature";
        String quand = entretien.getDateEntretien() != null
                ? entretien.getDateEntretien() + (entretien.getHeureDebut() != null ? " à " + entretien.getHeureDebut() : "")
                : "prochainement";

        notificationService.notifierUtilisateur(
                destinataireId,
                NotificationType.ENTRETIEN,
                NotificationPriority.IMPORTANT,
                "Entretien planifié",
                "Un entretien pour \"" + titreOffre + "\" a été planifié le " + quand + ".",
                "/candidat/mes-candidatures",
                null,
                candidature.getId(),
                candidature.getOffre() != null ? candidature.getOffre().getId() : null,
                entretien.getId(),
                false,
                "ENTRETIEN_PLANIFIE_" + entretien.getId()
        );
    }

    public EntretienResponse modifier(Long id, EntretienUpsertRequest request, Long utilisateurConnecteId) {
        Entretien entretien = trouver(id);
        appliquer(entretien, request, entretien.getRecruteurId());
        Entretien enregistre = entretienRepository.save(entretien);
        securityAuditService.enregistrerAction(
                utilisateurConnecteId, "ENTRETIEN_MODIFIE", "ENTRETIEN", enregistre.getId(), null
        );
        return versReponse(enregistre);
    }

    public EntretienResponse modifierStatut(Long id, String statut, Long utilisateurConnecteId) {
        Entretien entretien = trouver(id);
        entretien.setStatut(statut);
        Entretien enregistre = entretienRepository.save(entretien);
        securityAuditService.enregistrerAction(
                utilisateurConnecteId, "ENTRETIEN_STATUT_MODIFIE", "ENTRETIEN", enregistre.getId(), "Nouveau statut : " + statut
        );
        return versReponse(enregistre);
    }

    public void supprimer(Long id, Long utilisateurConnecteId) {
        entretienRepository.deleteById(id);
        securityAuditService.enregistrerAction(
                utilisateurConnecteId, "ENTRETIEN_SUPPRIME", "ENTRETIEN", id, null
        );
    }

    private void appliquer(Entretien entretien, EntretienUpsertRequest request, Long utilisateurConnecteId) {
        if (request.getCandidatureId() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "CANDIDATURE_REQUISE", "Sélectionnez une candidature.");
        }

        Candidature candidature = candidatureRepository.findById(request.getCandidatureId())
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "CANDIDATURE_INTROUVABLE",
                        "Candidature introuvable avec l'id : " + request.getCandidatureId()
                ));

        entretien.setCandidature(candidature);
        entretien.setRecruteurId(request.getRecruteurId() != null ? request.getRecruteurId() : utilisateurConnecteId);
        entretien.setDateEntretien(request.getDateEntretien());
        entretien.setHeureDebut(request.getHeureDebut());
        entretien.setHeureFin(request.getHeureFin());
        entretien.setType(request.getType());
        entretien.setLieuOuOutil(request.getLieuOuOutil());
        entretien.setNotes(request.getNotes());

        if (request.getStatut() != null && !request.getStatut().isBlank()) {
            entretien.setStatut(request.getStatut());
        }
    }

    private Entretien trouver(Long id) {
        return entretienRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "ENTRETIEN_INTROUVABLE",
                        "Entretien introuvable avec l'id : " + id
                ));
    }

    private EntretienResponse versReponse(Entretien entretien) {
        Candidature candidature = entretien.getCandidature();

        EntretienResponse reponse = new EntretienResponse();
        reponse.setId(entretien.getId());
        reponse.setCandidatureId(candidature.getId());

        if (candidature.getCandidat() != null) {
            reponse.setCandidatId(candidature.getCandidat().getId());
            reponse.setCandidatNom(
                    (candidature.getCandidat().getPrenom() + " " + candidature.getCandidat().getNom()).trim()
            );
            reponse.setCandidatEmail(candidature.getCandidat().getEmail());
        }

        if (candidature.getOffre() != null) {
            reponse.setOffreId(candidature.getOffre().getId());
            reponse.setOffreTitre(candidature.getOffre().getTitre());
            reponse.setEntreprise(candidature.getOffre().getEntreprise());
            reponse.setTypeContrat(candidature.getOffre().getTypeContrat());
        }

        reponse.setRecruteurId(entretien.getRecruteurId());
        if (entretien.getRecruteurId() != null) {
            utilisateurRepository.findById(entretien.getRecruteurId()).ifPresent(recruteur ->
                    reponse.setRecruteurNom((recruteur.getPrenom() + " " + recruteur.getNom()).trim())
            );
        }

        reponse.setDateEntretien(entretien.getDateEntretien());
        reponse.setHeureDebut(entretien.getHeureDebut());
        reponse.setHeureFin(entretien.getHeureFin());
        reponse.setType(entretien.getType());
        reponse.setLieuOuOutil(entretien.getLieuOuOutil());
        reponse.setStatut(entretien.getStatut());
        reponse.setNotes(entretien.getNotes());

        return reponse;
    }

    private String normaliser(String valeur) {
        if (valeur == null) {
            return "";
        }

        return valeur.trim().toLowerCase(Locale.FRENCH)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }
}
