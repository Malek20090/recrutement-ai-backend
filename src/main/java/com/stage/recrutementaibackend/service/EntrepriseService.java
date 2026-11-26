package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stage.recrutementaibackend.dto.EntrepriseDtos.EntrepriseDetailDto;
import com.stage.recrutementaibackend.dto.EntrepriseDtos.EntrepriseStatsDto;
import com.stage.recrutementaibackend.dto.EntrepriseDtos.EntrepriseSummaryDto;
import com.stage.recrutementaibackend.dto.EntrepriseDtos.EntrepriseUpsertRequest;
import com.stage.recrutementaibackend.dto.EntrepriseDtos.PageDto;
import com.stage.recrutementaibackend.dto.EntrepriseDtos.SecteurStatDto;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.Entreprise;
import com.stage.recrutementaibackend.entity.EntrepriseSuivie;
import com.stage.recrutementaibackend.entity.Offre;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import com.stage.recrutementaibackend.repository.EntrepriseRepository;
import com.stage.recrutementaibackend.repository.EntrepriseSuivieRepository;
import com.stage.recrutementaibackend.repository.OffreRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;
    private final OffreRepository offreRepository;
    private final EntrepriseSuivieRepository entrepriseSuivieRepository;
    private final CandidatRepository candidatRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ObjectMapper objectMapper;

    public EntrepriseService(
            EntrepriseRepository entrepriseRepository,
            OffreRepository offreRepository,
            EntrepriseSuivieRepository entrepriseSuivieRepository,
            CandidatRepository candidatRepository,
            UtilisateurRepository utilisateurRepository,
            ObjectMapper objectMapper
    ) {
        this.entrepriseRepository = entrepriseRepository;
        this.offreRepository = offreRepository;
        this.entrepriseSuivieRepository = entrepriseSuivieRepository;
        this.candidatRepository = candidatRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.objectMapper = objectMapper;
    }

    public PageDto<EntrepriseSummaryDto> rechercher(
            String recherche,
            String secteur,
            String taille,
            String localisation,
            String statut,
            String tri,
            int page,
            int size
    ) {
        List<Entreprise> toutes = entrepriseRepository.findAll();
        String rechercheNorm = normaliser(recherche);

        List<Entreprise> filtrees = toutes.stream()
                .filter(entreprise -> rechercheNorm.isBlank() ||
                        normaliser(entreprise.getNom()).contains(rechercheNorm) ||
                        normaliser(entreprise.getSecteur()).contains(rechercheNorm) ||
                        normaliser(entreprise.getLocalisation()).contains(rechercheNorm) ||
                        lireListe(entreprise.getTechnologiesJson()).stream()
                                .anyMatch(techno -> normaliser(techno).contains(rechercheNorm)))
                .filter(entreprise -> secteur == null || secteur.isBlank() || secteur.equals(entreprise.getSecteur()))
                .filter(entreprise -> taille == null || taille.isBlank() || taille.equals(entreprise.getTaille()))
                .filter(entreprise -> localisation == null || localisation.isBlank() || localisation.equals(entreprise.getLocalisation()))
                .filter(entreprise -> statut == null || statut.isBlank() ||
                        ("ACTIVE".equalsIgnoreCase(statut) == entreprise.isActive()))
                .collect(Collectors.toList());

        trier(filtrees, tri);

        long totalElements = filtrees.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalElements / size));
        int pageSecurise = Math.min(Math.max(page, 0), Math.max(totalPages - 1, 0));
        int debut = Math.min(pageSecurise * size, filtrees.size());
        int fin = Math.min(debut + size, filtrees.size());

        List<EntrepriseSummaryDto> contenu = filtrees.subList(debut, fin).stream()
                .map(this::versSummaryDto)
                .toList();

        return new PageDto<>(contenu, pageSecurise, size, totalElements, totalPages);
    }

    private void trier(List<Entreprise> entreprises, String tri) {
        Comparator<Entreprise> comparateur = switch (tri == null ? "" : tri) {
            case "anciennes" -> Comparator.comparing(Entreprise::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
            case "offres" -> Comparator.comparingInt(
                    (Entreprise entreprise) -> compterOffresActives(entreprise.getId())
            ).reversed();
            case "nom-asc" -> Comparator.comparing(
                    entreprise -> entreprise.getNom() == null ? "" : entreprise.getNom(),
                    String.CASE_INSENSITIVE_ORDER
            );
            case "nom-desc" -> Comparator.comparing(
                    (Entreprise entreprise) -> entreprise.getNom() == null ? "" : entreprise.getNom(),
                    String.CASE_INSENSITIVE_ORDER
            ).reversed();
            default -> Comparator.comparing(Entreprise::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed();
        };

        entreprises.sort(comparateur);
    }

    public EntrepriseDetailDto getDetail(Long id, Long utilisateurId) {
        Entreprise entreprise = trouver(id);
        EntrepriseDetailDto dto = versDetailDto(entreprise);

        if (utilisateurId != null) {
            candidatRepository.findByUtilisateurId(utilisateurId).ifPresent(candidat ->
                    dto.setSuivie(entrepriseSuivieRepository
                            .findByCandidatIdAndEntrepriseId(candidat.getId(), id)
                            .isPresent())
            );
        }

        return dto;
    }

    public List<com.stage.recrutementaibackend.dto.OffreDtos.OffreResponse> getOffres(Long entrepriseId) {
        trouver(entrepriseId);

        return offreRepository.findByEntrepriseId(entrepriseId).stream()
                .map(this::offreVersReponseSimplifiee)
                .toList();
    }

    private com.stage.recrutementaibackend.dto.OffreDtos.OffreResponse offreVersReponseSimplifiee(Offre offre) {
        com.stage.recrutementaibackend.dto.OffreDtos.OffreResponse reponse =
                new com.stage.recrutementaibackend.dto.OffreDtos.OffreResponse();
        reponse.setId(offre.getId());
        reponse.setTitre(offre.getTitre());
        reponse.setDescription(offre.getDescription());
        reponse.setVille(offre.getVille());
        reponse.setSalaire(offre.getSalaire());
        reponse.setSalaireMin(offre.getSalaireMin());
        reponse.setSalaireMax(offre.getSalaireMax());
        reponse.setDatePublication(offre.getDatePublication());
        reponse.setTypeContrat(offre.getTypeContrat());
        reponse.setModeTravail(offre.getModeTravail());
        reponse.setCompetencesObligatoires(lireListe(offre.getCompetencesObligatoiresJson()));
        reponse.setStatut(offre.getStatut() != null ? offre.getStatut() : "ACTIVE");
        return reponse;
    }

    public EntrepriseStatsDto getStats() {
        List<Entreprise> toutes = entrepriseRepository.findAll();
        LocalDateTime seuilSemaine = LocalDateTime.now().minusDays(7);

        EntrepriseStatsDto stats = new EntrepriseStatsDto();
        stats.setTotal(toutes.size());
        stats.setActives(toutes.stream().filter(Entreprise::isActive).count());
        stats.setNouvellesCetteSemaine(toutes.stream()
                .filter(entreprise -> entreprise.getCreatedAt() != null && entreprise.getCreatedAt().isAfter(seuilSemaine))
                .count());
        stats.setSecteursCount(toutes.stream()
                .map(Entreprise::getSecteur)
                .filter(secteur -> secteur != null && !secteur.isBlank())
                .distinct()
                .count());

        return stats;
    }

    public List<SecteurStatDto> getSecteurs() {
        List<Entreprise> toutes = entrepriseRepository.findAll();

        Map<String, Long> comptes = toutes.stream()
                .map(Entreprise::getSecteur)
                .filter(secteur -> secteur != null && !secteur.isBlank())
                .collect(Collectors.groupingBy(secteur -> secteur, Collectors.counting()));

        return comptes.entrySet().stream()
                .map(entree -> new SecteurStatDto(entree.getKey(), entree.getValue()))
                .sorted(Comparator.comparingLong(SecteurStatDto::getNombre).reversed())
                .toList();
    }

    public EntrepriseDetailDto creer(EntrepriseUpsertRequest request) {
        Entreprise entreprise = new Entreprise();
        appliquer(entreprise, request);
        return versDetailDto(entrepriseRepository.save(entreprise));
    }

    public EntrepriseDetailDto modifier(Long id, EntrepriseUpsertRequest request) {
        Entreprise entreprise = trouver(id);
        appliquer(entreprise, request);
        return versDetailDto(entrepriseRepository.save(entreprise));
    }

    public EntrepriseDetailDto getMonEntreprise(Long utilisateurId) {
        Utilisateur utilisateur = trouverUtilisateur(utilisateurId);

        if (utilisateur.getEntrepriseId() == null) {
            throw new BusinessException(
                    HttpStatus.NOT_FOUND,
                    "AUCUNE_ENTREPRISE_LIEE",
                    "Aucune entreprise n'est encore liée à ce compte."
            );
        }

        return versDetailDto(trouver(utilisateur.getEntrepriseId()));
    }

    public EntrepriseDetailDto creerPourRecruteur(Long utilisateurId, EntrepriseUpsertRequest request) {
        Utilisateur utilisateur = trouverUtilisateur(utilisateurId);

        if (utilisateur.getEntrepriseId() != null) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "ENTREPRISE_DEJA_LIEE",
                    "Ce compte gère déjà une entreprise."
            );
        }

        Entreprise entreprise = new Entreprise();
        appliquer(entreprise, request);
        entreprise = entrepriseRepository.save(entreprise);

        utilisateur.setEntrepriseId(entreprise.getId());
        utilisateurRepository.save(utilisateur);

        return versDetailDto(entreprise);
    }

    public EntrepriseDetailDto modifierMonEntreprise(Long utilisateurId, EntrepriseUpsertRequest request) {
        Utilisateur utilisateur = trouverUtilisateur(utilisateurId);

        if (utilisateur.getEntrepriseId() == null) {
            throw new BusinessException(
                    HttpStatus.NOT_FOUND,
                    "AUCUNE_ENTREPRISE_LIEE",
                    "Aucune entreprise n'est encore liée à ce compte."
            );
        }

        Entreprise entreprise = trouver(utilisateur.getEntrepriseId());
        appliquer(entreprise, request);
        return versDetailDto(entrepriseRepository.save(entreprise));
    }

    private void appliquer(Entreprise entreprise, EntrepriseUpsertRequest request) {
        entreprise.setNom(request.getNom());
        entreprise.setLogoUrl(request.getLogoUrl());
        entreprise.setCoverImageUrl(request.getCoverImageUrl());
        entreprise.setSecteur(request.getSecteur());
        entreprise.setSiteWeb(request.getSiteWeb());
        entreprise.setLocalisation(request.getLocalisation());
        entreprise.setDescription(request.getDescription());
        entreprise.setTaille(request.getTaille());
        entreprise.setAnneeCreation(request.getAnneeCreation());
        entreprise.setEmployeeCount(request.getEmployeeCount());
        entreprise.setTechnologiesJson(versJson(request.getTechnologies()));
        entreprise.setLinkedinUrl(request.getLinkedinUrl());
        entreprise.setFacebookUrl(request.getFacebookUrl());
        entreprise.setInstagramUrl(request.getInstagramUrl());
        entreprise.setTwitterUrl(request.getTwitterUrl());
        entreprise.setContactNom(request.getContactNom());
        entreprise.setContactEmail(request.getContactEmail());
        entreprise.setContactTelephone(request.getContactTelephone());
        entreprise.setContactPoste(request.getContactPoste());

        if (request.getActive() != null) {
            entreprise.setActive(request.getActive());
        }
    }

    public void suivre(Long utilisateurId, Long entrepriseId) {
        Candidat candidat = trouverCandidat(utilisateurId);
        trouver(entrepriseId);

        if (entrepriseSuivieRepository.findByCandidatIdAndEntrepriseId(candidat.getId(), entrepriseId).isPresent()) {
            return;
        }

        entrepriseSuivieRepository.save(new EntrepriseSuivie(candidat.getId(), entrepriseId));
    }

    public void neplusSuivre(Long utilisateurId, Long entrepriseId) {
        Candidat candidat = trouverCandidat(utilisateurId);
        entrepriseSuivieRepository.deleteByCandidatIdAndEntrepriseId(candidat.getId(), entrepriseId);
    }

    public List<EntrepriseSummaryDto> getSuivies(Long utilisateurId) {
        Candidat candidat = trouverCandidat(utilisateurId);

        Set<Long> idsSuivis = entrepriseSuivieRepository.findByCandidatId(candidat.getId()).stream()
                .map(EntrepriseSuivie::getEntrepriseId)
                .collect(Collectors.toSet());

        return entrepriseRepository.findAllById(idsSuivis).stream()
                .map(this::versSummaryDto)
                .toList();
    }

    private Entreprise trouver(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "ENTREPRISE_INTROUVABLE",
                        "Entreprise introuvable avec l'id : " + id
                ));
    }

    private Utilisateur trouverUtilisateur(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "UTILISATEUR_INTROUVABLE",
                        "Utilisateur introuvable."
                ));
    }

    private Candidat trouverCandidat(Long utilisateurId) {
        return candidatRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "CANDIDAT_INTROUVABLE",
                        "Profil candidat introuvable pour cet utilisateur."
                ));
    }

    private int compterOffresActives(Long entrepriseId) {
        return (int) offreRepository.findByEntrepriseId(entrepriseId).stream()
                .filter(offre -> offre.getStatut() == null || "ACTIVE".equalsIgnoreCase(offre.getStatut()))
                .count();
    }

    private EntrepriseSummaryDto versSummaryDto(Entreprise entreprise) {
        EntrepriseSummaryDto dto = new EntrepriseSummaryDto();
        dto.setId(entreprise.getId());
        dto.setNom(entreprise.getNom());
        dto.setLogoUrl(entreprise.getLogoUrl());
        dto.setSecteur(entreprise.getSecteur());
        dto.setTaille(entreprise.getTaille());
        dto.setLocalisation(entreprise.getLocalisation());
        dto.setActive(entreprise.isActive());
        dto.setVerified(entreprise.isVerified());
        dto.setActiveOffersCount(compterOffresActives(entreprise.getId()));
        dto.setCreatedAt(entreprise.getCreatedAt());
        return dto;
    }

    private EntrepriseDetailDto versDetailDto(Entreprise entreprise) {
        EntrepriseDetailDto dto = new EntrepriseDetailDto();
        dto.setId(entreprise.getId());
        dto.setNom(entreprise.getNom());
        dto.setLogoUrl(entreprise.getLogoUrl());
        dto.setSecteur(entreprise.getSecteur());
        dto.setTaille(entreprise.getTaille());
        dto.setLocalisation(entreprise.getLocalisation());
        dto.setActive(entreprise.isActive());
        dto.setVerified(entreprise.isVerified());
        dto.setActiveOffersCount(compterOffresActives(entreprise.getId()));
        dto.setCreatedAt(entreprise.getCreatedAt());
        dto.setSiteWeb(entreprise.getSiteWeb());
        dto.setDescription(entreprise.getDescription());
        dto.setAnneeCreation(entreprise.getAnneeCreation());
        dto.setEmployeeCount(entreprise.getEmployeeCount());
        dto.setCoverImageUrl(entreprise.getCoverImageUrl());
        dto.setTechnologies(lireListe(entreprise.getTechnologiesJson()));
        dto.setLinkedinUrl(entreprise.getLinkedinUrl());
        dto.setFacebookUrl(entreprise.getFacebookUrl());
        dto.setInstagramUrl(entreprise.getInstagramUrl());
        dto.setTwitterUrl(entreprise.getTwitterUrl());
        dto.setContactNom(entreprise.getContactNom());
        dto.setContactEmail(entreprise.getContactEmail());
        dto.setContactTelephone(entreprise.getContactTelephone());
        dto.setContactPoste(entreprise.getContactPoste());
        return dto;
    }

    private List<String> lireListe(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }

        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (JsonProcessingException exception) {
            return List.of();
        }
    }

    private String versJson(List<String> valeurs) {
        if (valeurs == null || valeurs.isEmpty()) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(valeurs);
        } catch (JsonProcessingException exception) {
            return null;
        }
    }

    private String normaliser(String valeur) {
        if (valeur == null) {
            return "";
        }

        String decompose = valeur.trim().toLowerCase(Locale.FRENCH)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return decompose;
    }
}
