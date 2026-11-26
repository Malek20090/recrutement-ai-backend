package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.CandidatDtos.CandidatDetailResponse;
import com.stage.recrutementaibackend.dto.CandidatDtos.HistoriqueEvenement;
import com.stage.recrutementaibackend.dto.CvDtos.CvProfilResponse;
import com.stage.recrutementaibackend.entity.AuditLog;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.entity.Entretien;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.AuditLogRepository;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.EntretienRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CandidatService {

    private final CandidatRepository candidatRepository;
    private final CandidatureRepository candidatureRepository;
    private final EntretienRepository entretienRepository;
    private final AuditLogRepository auditLogRepository;
    private final AccesEntrepriseService accesEntrepriseService;
    private final CvProfilService cvProfilService;
    private final SecurityAuditService securityAuditService;

    public CandidatService(
            CandidatRepository candidatRepository,
            CandidatureRepository candidatureRepository,
            EntretienRepository entretienRepository,
            AuditLogRepository auditLogRepository,
            AccesEntrepriseService accesEntrepriseService,
            CvProfilService cvProfilService,
            SecurityAuditService securityAuditService
    ) {
        this.candidatRepository = candidatRepository;
        this.candidatureRepository = candidatureRepository;
        this.entretienRepository = entretienRepository;
        this.auditLogRepository = auditLogRepository;
        this.accesEntrepriseService = accesEntrepriseService;
        this.cvProfilService = cvProfilService;
        this.securityAuditService = securityAuditService;
    }

    /**
     * Fonctionnalité ajoutée (isolation multi-entreprise) : un recruteur ou
     * un manager ne voit que les candidats ayant postulé à une offre de sa
     * propre entreprise — pas l'ensemble de la base de candidats de la
     * plateforme, voir {@link AccesEntrepriseService}. ADMIN et les comptes
     * sans entreprise rattachée gardent le comportement historique (tout).
     */
    public List<Candidat> getAllCandidats(Authentication authentication) {
        Long entrepriseId = accesEntrepriseService.entrepriseConnecte(authentication);

        if (entrepriseId == null) {
            return candidatRepository.findAll();
        }

        return candidatsDeLEntreprise(entrepriseId);
    }

    private List<Candidat> candidatsDeLEntreprise(Long entrepriseId) {
        Map<Long, Candidat> candidats = new LinkedHashMap<>();

        for (Candidature candidature : candidatureRepository.findByOffre_EntrepriseId(entrepriseId)) {
            Candidat candidat = candidature.getCandidat();
            if (candidat != null) {
                candidats.putIfAbsent(candidat.getId(), candidat);
            }
        }

        return candidats.values().stream()
                .sorted(Comparator.comparing(Candidat::getId))
                .toList();
    }

    public Candidat ajouterCandidat(Candidat candidat, Authentication authentication) {
        Candidat enregistre = candidatRepository.save(candidat);
        securityAuditService.enregistrerAction(
                idUtilisateurConnecte(authentication), "CANDIDAT_CREE", "CANDIDAT", enregistre.getId(), null
        );
        return enregistre;
    }

    public Candidat modifierCandidat(
            Long id,
            Candidat candidatModifie,
            Authentication authentication
    ) {
        Candidat candidatExistant = candidatRepository
                .findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Candidat introuvable avec l'id : " + id
                        )
                );
        verifierAccesCandidat(candidatExistant, authentication);

        candidatExistant.setNom(candidatModifie.getNom());
        candidatExistant.setPrenom(candidatModifie.getPrenom());
        candidatExistant.setEmail(candidatModifie.getEmail());
        candidatExistant.setTelephone(
                candidatModifie.getTelephone()
        );

        if (candidatModifie.getStatut() != null && !candidatModifie.getStatut().isBlank()) {
            candidatExistant.setStatut(candidatModifie.getStatut());
        }
        candidatExistant.setSource(candidatModifie.getSource());

        Candidat enregistre = candidatRepository.save(candidatExistant);
        securityAuditService.enregistrerAction(
                idUtilisateurConnecte(authentication), "CANDIDAT_MODIFIE", "CANDIDAT", enregistre.getId(), null
        );
        return enregistre;
    }

    /**
     * Fonctionnalité ajoutée : changement rapide du statut du candidat
     * (sélecteur "Statut du candidat" de la fiche détail recruteur), séparé
     * du PUT complet.
     */
    public Candidat modifierStatut(Long id, String statut, Authentication authentication) {
        if (statut == null || statut.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "STATUT_REQUIS", "Le statut est obligatoire.");
        }

        Candidat candidat = candidatRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "CANDIDAT_INTROUVABLE", "Candidat introuvable avec l'id : " + id
                ));
        verifierAccesCandidat(candidat, authentication);
        candidat.setStatut(statut);

        Candidat enregistre = candidatRepository.save(candidat);
        securityAuditService.enregistrerAction(
                idUtilisateurConnecte(authentication),
                "CANDIDAT_STATUT_MODIFIE",
                "CANDIDAT",
                enregistre.getId(),
                "Nouveau statut : " + statut
        );
        return enregistre;
    }

    public void supprimerCandidat(Long id, Authentication authentication) {
        Candidat candidat = candidatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Candidat introuvable avec l'id : " + id
                ));
        verifierAccesCandidat(candidat, authentication);

        candidatRepository.deleteById(id);
    }

    public List<Candidat> rechercherParNom(String nom, Authentication authentication) {
        List<Candidat> resultats = candidatRepository.findByNomContainingIgnoreCase(nom);
        Long entrepriseId = accesEntrepriseService.entrepriseConnecte(authentication);

        if (entrepriseId == null) {
            return resultats;
        }

        Set<Long> idsAutorises = candidatsDeLEntreprise(entrepriseId).stream()
                .map(Candidat::getId)
                .collect(Collectors.toSet());

        return resultats.stream()
                .filter(candidat -> idsAutorises.contains(candidat.getId()))
                .toList();
    }

    public Candidat getCandidatById(Long id, Authentication authentication) {
        Candidat candidat = candidatRepository.findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Candidat introuvable avec l'id : " + id
                        )
                );
        verifierAccesCandidat(candidat, authentication);
        return candidat;
    }

    /**
     * Fonctionnalité ajoutée : fiche candidat agrégée pour la page de détail
     * recruteur (/recruteur/candidats/:id). Combine l'entité Candidat, son
     * CV structuré (CvProfil, via le compte utilisateur rattaché s'il
     * existe) et des compteurs dérivés — jamais de donnée inventée : un
     * candidat sans compte rattaché ou sans CV rempli garde des champs null.
     */
    public CandidatDetailResponse getDetail(Long id, Authentication authentication) {
        Candidat candidat = getCandidatById(id, authentication);

        CandidatDetailResponse dto = new CandidatDetailResponse();
        dto.setId(candidat.getId());
        dto.setNom(candidat.getNom());
        dto.setPrenom(candidat.getPrenom());
        dto.setEmail(candidat.getEmail());
        dto.setTelephone(candidat.getTelephone());
        dto.setStatut(candidat.getStatut());
        dto.setSource(candidat.getSource());

        Utilisateur utilisateur = candidat.getUtilisateur();
        if (utilisateur != null) {
            dto.setDateInscription(utilisateur.getDateCreation());

            CvProfilResponse cv = cvProfilService.getByUtilisateurId(utilisateur.getId());
            if (cv != null) {
                dto.setLocalisation(cv.getLocalisation());
                dto.setTitreProfessionnel(cv.getTitreProfessionnel());
                dto.setCompetences(cv.getCompetences());
                dto.setExperiences(cv.getExperiences());
                dto.setFormations(cv.getFormations());
            }
        }

        dto.setNombreCandidatures(candidatureRepository.findByCandidatId(id).size());
        dto.setNombreEntretiens(entretienRepository.findByCandidature_CandidatId(id).size());

        return dto;
    }

    /**
     * Fonctionnalité ajoutée : historique réel du candidat (onglet
     * Historique de la fiche détail), reconstitué à partir du journal
     * d'audit déjà utilisé pour les candidatures/entretiens — combine les
     * événements propres au candidat et ceux de ses candidatures/entretiens.
     * Jamais d'événement fabriqué : un candidat sans activité journalisée
     * a simplement un historique vide.
     */
    public List<HistoriqueEvenement> getHistorique(Long id, Authentication authentication) {
        getCandidatById(id, authentication);

        List<Long> candidatureIds = candidatureRepository.findByCandidatId(id).stream()
                .map(Candidature::getId)
                .toList();
        List<Long> entretienIds = entretienRepository.findByCandidature_CandidatId(id).stream()
                .map(Entretien::getId)
                .toList();

        List<AuditLog> entrees = new ArrayList<>(auditLogRepository.findByEntiteAndEntiteId("CANDIDAT", id));
        for (Long candidatureId : candidatureIds) {
            entrees.addAll(auditLogRepository.findByEntiteAndEntiteId("CANDIDATURE", candidatureId));
        }
        for (Long entretienId : entretienIds) {
            entrees.addAll(auditLogRepository.findByEntiteAndEntiteId("ENTRETIEN", entretienId));
        }

        return entrees.stream()
                .sorted(Comparator.comparing(AuditLog::getDateAction).reversed())
                .limit(50)
                .map(this::versHistoriqueEvenement)
                .toList();
    }

    private HistoriqueEvenement versHistoriqueEvenement(AuditLog log) {
        HistoriqueEvenement evenement = new HistoriqueEvenement();
        evenement.setDate(log.getDateAction());
        evenement.setAction(log.getAction());
        evenement.setDetails(log.getDetails());
        return evenement;
    }

    private Long idUtilisateurConnecte(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /**
     * Fonctionnalité ajoutée (isolation multi-entreprise) : un recruteur/
     * manager ne peut consulter/modifier/supprimer une fiche candidat que
     * si ce candidat a postulé à au moins une offre de sa propre entreprise.
     */
    private void verifierAccesCandidat(Candidat candidat, Authentication authentication) {
        Long entrepriseId = accesEntrepriseService.entrepriseConnecte(authentication);

        if (entrepriseId == null) {
            return;
        }

        boolean lieALEntreprise = candidatureRepository.findByCandidatId(candidat.getId()).stream()
                .anyMatch(candidature -> candidature.getOffre() != null
                        && entrepriseId.equals(candidature.getOffre().getEntrepriseId()));

        if (!lieALEntreprise) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Ce candidat n'a pas postulé à une offre de votre entreprise."
            );
        }
    }

    public Candidat ensureCandidatForUtilisateur(Utilisateur utilisateur) {
        return candidatRepository.findByUtilisateurId(utilisateur.getId())
                .orElseGet(() -> {
                    Candidat candidat = new Candidat();
                    candidat.setNom(utilisateur.getNom());
                    candidat.setPrenom(utilisateur.getPrenom());
                    candidat.setEmail(utilisateur.getEmail());
                    candidat.setTelephone(utilisateur.getTelephone());
                    candidat.setUtilisateur(utilisateur);
                    return candidatRepository.save(candidat);
                });
    }
}
