package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stage.recrutementaibackend.dto.CvDtos.CvProfilResponse;
import com.stage.recrutementaibackend.dto.OffreDtos.EntrepriseDto;
import com.stage.recrutementaibackend.dto.OffreDtos.LangueRequiseDto;
import com.stage.recrutementaibackend.dto.OffreDtos.MatchResultDto;
import com.stage.recrutementaibackend.dto.OffreDtos.OffreRequest;
import com.stage.recrutementaibackend.dto.OffreDtos.OffreResponse;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.Entreprise;
import com.stage.recrutementaibackend.entity.Offre;
import com.stage.recrutementaibackend.entity.OffreSauvegardee;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.EntrepriseRepository;
import com.stage.recrutementaibackend.repository.OffreRepository;
import com.stage.recrutementaibackend.repository.OffreSauvegardeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class OffreService {

    private final OffreRepository offreRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final CandidatureRepository candidatureRepository;
    private final OffreSauvegardeeRepository offreSauvegardeeRepository;
    private final CandidatRepository candidatRepository;
    private final CvProfilService cvProfilService;
    private final MatchingService matchingService;
    private final ObjectMapper objectMapper;
    private final AccesEntrepriseService accesEntrepriseService;

    public OffreService(
            OffreRepository offreRepository,
            EntrepriseRepository entrepriseRepository,
            CandidatureRepository candidatureRepository,
            OffreSauvegardeeRepository offreSauvegardeeRepository,
            CandidatRepository candidatRepository,
            CvProfilService cvProfilService,
            MatchingService matchingService,
            ObjectMapper objectMapper,
            AccesEntrepriseService accesEntrepriseService
    ) {
        this.offreRepository = offreRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.candidatureRepository = candidatureRepository;
        this.offreSauvegardeeRepository = offreSauvegardeeRepository;
        this.candidatRepository = candidatRepository;
        this.cvProfilService = cvProfilService;
        this.matchingService = matchingService;
        this.objectMapper = objectMapper;
        this.accesEntrepriseService = accesEntrepriseService;
    }

    /**
     * Fonctionnalité ajoutée (isolation multi-entreprise) : pour un
     * recruteur/manager rattaché à une entreprise, ne renvoie que les offres
     * de SA propre entreprise (utilisé par la page de gestion "Offres" du
     * recruteur). Pour tout le monde d'autre — candidat, non authentifié,
     * ADMIN, ou compte sans entreprise rattachée — le comportement
     * historique est préservé : toutes les offres, tous statuts confondus
     * (utilisé par la page de recherche d'offres du candidat, qui doit
     * pouvoir parcourir les offres de toutes les entreprises).
     */
    public List<OffreResponse> getAllOffres(Authentication authentication) {
        Long entrepriseId = accesEntrepriseService.entrepriseConnecte(authentication);

        List<Offre> offres = entrepriseId == null
                ? offreRepository.findAll()
                : offreRepository.findByEntrepriseId(entrepriseId);

        return offres.stream()
                .map(this::versReponse)
                .toList();
    }

    public OffreResponse ajouterOffre(OffreRequest request) {
        Offre offre = new Offre();
        appliquerRequete(offre, request);
        return versReponse(offreRepository.save(offre));
    }

    public Offre getOffreById(Long id) {
        return offreRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Offre introuvable avec l'id : " + id));
    }

    public OffreResponse modifierOffre(Long id, OffreRequest request, Authentication authentication) {
        Offre offreExistante = offreRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Offre introuvable"));

        accesEntrepriseService.verifierAppartenance(authentication, offreExistante.getEntrepriseId());

        appliquerRequete(offreExistante, request);

        return versReponse(offreRepository.save(offreExistante));
    }

    private void appliquerRequete(Offre cible, OffreRequest request) {
        cible.setTitre(request.getTitre());
        cible.setDescription(request.getDescription());
        cible.setVille(request.getVille());
        cible.setSalaire(request.getSalaire());
        cible.setSalaireMin(request.getSalaireMin());
        cible.setSalaireMax(request.getSalaireMax());
        cible.setDatePublication(request.getDatePublication());
        cible.setDateExpiration(request.getDateExpiration());
        cible.setTypeContrat(request.getTypeContrat());
        cible.setModeTravail(request.getModeTravail());
        cible.setNiveauExperience(request.getNiveauExperience());
        cible.setExperienceMinAnnees(request.getExperienceMinAnnees());
        cible.setNiveauEtudes(request.getNiveauEtudes());
        cible.setReference(request.getReference());
        cible.setStatut(request.getStatut());
        cible.setResponsabilitesJson(versJson(request.getResponsabilites()));
        cible.setPrerequisJson(versJson(request.getPrerequis()));
        cible.setCompetencesObligatoiresJson(versJson(request.getCompetencesObligatoires()));
        cible.setCompetencesSouhaiteesJson(versJson(request.getCompetencesSouhaitees()));
        cible.setLanguesRequisesJson(versJson(request.getLanguesRequises()));
        cible.setAvantagesJson(versJson(request.getAvantages()));

        Long entrepriseId = resoudreEntreprise(request.getEntreprise());
        cible.setEntrepriseId(entrepriseId);
        cible.setEntreprise(request.getEntreprise() != null ? request.getEntreprise().getNom() : null);
    }

    private Long resoudreEntreprise(EntrepriseDto dto) {
        if (dto == null || (estVide(dto.getNom()) && dto.getId() == null)) {
            return null;
        }

        Entreprise entreprise = null;

        if (dto.getId() != null) {
            entreprise = entrepriseRepository.findById(dto.getId()).orElse(null);
        }

        if (entreprise == null && !estVide(dto.getNom())) {
            entreprise = entrepriseRepository.findByNomIgnoreCase(dto.getNom().trim()).orElse(null);
        }

        if (entreprise == null) {
            entreprise = new Entreprise();
        }

        if (!estVide(dto.getNom())) {
            entreprise.setNom(dto.getNom().trim());
        }

        entreprise.setLogoUrl(videVersNull(dto.getLogoUrl()));
        entreprise.setSecteur(videVersNull(dto.getSecteur()));
        entreprise.setSiteWeb(videVersNull(dto.getSiteWeb()));
        entreprise.setLocalisation(videVersNull(dto.getLocalisation()));
        entreprise.setDescription(videVersNull(dto.getDescription()));
        entreprise.setTaille(videVersNull(dto.getTaille()));
        entreprise.setContactNom(videVersNull(dto.getContactNom()));
        entreprise.setContactEmail(videVersNull(dto.getContactEmail()));
        entreprise.setContactTelephone(videVersNull(dto.getContactTelephone()));
        entreprise.setContactPoste(videVersNull(dto.getContactPoste()));

        if (dto.getAnneeCreation() != null) {
            entreprise.setAnneeCreation(dto.getAnneeCreation());
        }

        return entrepriseRepository.save(entreprise).getId();
    }

    private boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }

    private String videVersNull(String valeur) {
        return estVide(valeur) ? null : valeur.trim();
    }

    private String versJson(Object valeur) {
        if (valeur == null || (valeur instanceof List<?> liste && liste.isEmpty())) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(valeur);
        } catch (JsonProcessingException exception) {
            return null;
        }
    }

    public void supprimerOffre(Long id, Authentication authentication) {
        Offre offre = getOffreById(id);
        accesEntrepriseService.verifierAppartenance(authentication, offre.getEntrepriseId());

        offreRepository.deleteById(id);
    }

    public List<Offre> rechercherParTitre(String titre) {
        return offreRepository.findByTitreContainingIgnoreCase(titre);
    }

    public OffreResponse getOffreResponseById(Long id) {
        return versReponse(getOffreById(id));
    }

    public List<OffreResponse> getOffresSimilaires(Long id, int limite) {
        Offre reference = getOffreById(id);
        Set<String> competencesReference = new HashSet<>();
        competencesReference.addAll(lireListe(reference.getCompetencesObligatoiresJson()));
        competencesReference.addAll(lireListe(reference.getCompetencesSouhaiteesJson()));

        List<Offre> toutes = offreRepository.findAll();
        List<Offre> candidates = new ArrayList<>();

        for (Offre offre : toutes) {
            if (offre.getId().equals(id)) {
                continue;
            }

            boolean memeEntreprise = reference.getEntreprise() != null
                    && reference.getEntreprise().equalsIgnoreCase(offre.getEntreprise());

            Set<String> competencesOffre = new HashSet<>();
            competencesOffre.addAll(lireListe(offre.getCompetencesObligatoiresJson()));
            competencesOffre.addAll(lireListe(offre.getCompetencesSouhaiteesJson()));
            competencesOffre.retainAll(competencesReference);
            boolean competencesCommunes = !competencesOffre.isEmpty();

            boolean memeVille = reference.getVille() != null
                    && reference.getVille().equalsIgnoreCase(offre.getVille());

            if (memeEntreprise || competencesCommunes || memeVille) {
                candidates.add(offre);
            }
        }

        return candidates.stream()
                .sorted(Comparator.comparing(Offre::getId).reversed())
                .limit(limite)
                .map(this::versReponse)
                .toList();
    }

    public MatchResultDto calculerMatch(Long utilisateurId, Long offreId) {
        Offre offre = getOffreById(offreId);
        CvProfilResponse cv = cvProfilService.getOrCreate(utilisateurId);
        return matchingService.calculerMatch(cv, offre);
    }

    public List<Long> getIdsSauvegardes(Long utilisateurId) {
        Candidat candidat = trouverCandidat(utilisateurId);
        return offreSauvegardeeRepository.findByCandidatId(candidat.getId())
                .stream()
                .map(OffreSauvegardee::getOffreId)
                .toList();
    }

    public void sauvegarderOffre(Long utilisateurId, Long offreId) {
        Candidat candidat = trouverCandidat(utilisateurId);
        getOffreById(offreId);

        if (offreSauvegardeeRepository.findByCandidatIdAndOffreId(candidat.getId(), offreId).isPresent()) {
            return;
        }

        offreSauvegardeeRepository.save(new OffreSauvegardee(candidat.getId(), offreId));
    }

    @Transactional
    public void retirerOffreSauvegardee(Long utilisateurId, Long offreId) {
        Candidat candidat = trouverCandidat(utilisateurId);
        offreSauvegardeeRepository.deleteByCandidatIdAndOffreId(candidat.getId(), offreId);
    }

    private Candidat trouverCandidat(Long utilisateurId) {
        return candidatRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "CANDIDAT_INTROUVABLE",
                        "Profil candidat introuvable pour cet utilisateur."
                ));
    }

    private OffreResponse versReponse(Offre offre) {
        OffreResponse reponse = new OffreResponse();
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
        reponse.setNiveauExperience(offre.getNiveauExperience());
        reponse.setExperienceMinAnnees(offre.getExperienceMinAnnees());
        reponse.setNiveauEtudes(offre.getNiveauEtudes());
        reponse.setResponsabilites(lireListe(offre.getResponsabilitesJson()));
        reponse.setPrerequis(lireListe(offre.getPrerequisJson()));
        reponse.setCompetencesObligatoires(lireListe(offre.getCompetencesObligatoiresJson()));
        reponse.setCompetencesSouhaitees(lireListe(offre.getCompetencesSouhaiteesJson()));
        reponse.setLanguesRequises(lireLanguesRequises(offre.getLanguesRequisesJson()));
        reponse.setAvantages(lireListe(offre.getAvantagesJson()));
        reponse.setDateExpiration(offre.getDateExpiration());
        reponse.setReference(
                offre.getReference() != null && !offre.getReference().isBlank()
                        ? offre.getReference()
                        : "JOB-" + Year.now().getValue() + "-" + String.format(Locale.ROOT, "%03d", offre.getId())
        );
        reponse.setStatut(offre.getStatut() != null ? offre.getStatut() : "ACTIVE");
        reponse.setNombreCandidatures(candidatureRepository.findByOffreId(offre.getId()).size());
        reponse.setEntreprise(versEntrepriseDto(offre));

        return reponse;
    }

    private EntrepriseDto versEntrepriseDto(Offre offre) {
        EntrepriseDto dto = new EntrepriseDto();

        if (offre.getEntrepriseId() != null) {
            Entreprise entreprise = entrepriseRepository.findById(offre.getEntrepriseId()).orElse(null);

            if (entreprise != null) {
                dto.setId(entreprise.getId());
                dto.setNom(entreprise.getNom());
                dto.setLogoUrl(entreprise.getLogoUrl());
                dto.setSecteur(entreprise.getSecteur());
                dto.setSiteWeb(entreprise.getSiteWeb());
                dto.setLocalisation(entreprise.getLocalisation());
                dto.setDescription(entreprise.getDescription());
                dto.setTaille(entreprise.getTaille());
                dto.setAnneeCreation(entreprise.getAnneeCreation());
                dto.setContactNom(entreprise.getContactNom());
                dto.setContactEmail(entreprise.getContactEmail());
                dto.setContactTelephone(entreprise.getContactTelephone());
                dto.setContactPoste(entreprise.getContactPoste());
                return dto;
            }
        }

        // Aucune fiche entreprise détaillée : on renvoie une entreprise "fantôme"
        // construite uniquement à partir du nom texte historique de l'offre.
        dto.setNom(offre.getEntreprise());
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

    private List<LangueRequiseDto> lireLanguesRequises(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }

        try {
            return objectMapper.readValue(json, new TypeReference<List<LangueRequiseDto>>() {
            });
        } catch (JsonProcessingException exception) {
            return List.of();
        }
    }
}
