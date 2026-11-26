package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stage.recrutementaibackend.dto.PublicCarrieresDtos.PublicEntrepriseDto;
import com.stage.recrutementaibackend.dto.PublicCarrieresDtos.PublicOffreDto;
import com.stage.recrutementaibackend.entity.Entreprise;
import com.stage.recrutementaibackend.entity.Offre;
import com.stage.recrutementaibackend.repository.EntrepriseRepository;
import com.stage.recrutementaibackend.repository.OffreRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Fonctionnalité ajoutée : page publique "Carrières", accessible sans
 * authentification (voir SecurityConfig, /api/public/**). Ne renvoie que
 * les entreprises actives (Entreprise#isActive) et leurs offres actives
 * (même convention que EntrepriseService#compterOffresActives : statut nul
 * ou "ACTIVE"), et n'expose jamais les coordonnées de contact internes.
 */
@Service
public class PublicCarrieresService {

    private final EntrepriseRepository entrepriseRepository;
    private final OffreRepository offreRepository;
    private final ObjectMapper objectMapper;

    public PublicCarrieresService(
            EntrepriseRepository entrepriseRepository,
            OffreRepository offreRepository,
            ObjectMapper objectMapper
    ) {
        this.entrepriseRepository = entrepriseRepository;
        this.offreRepository = offreRepository;
        this.objectMapper = objectMapper;
    }

    public PublicEntrepriseDto getEntreprisePublique(Long entrepriseId) {
        Entreprise entreprise = entrepriseActive(entrepriseId);
        return versEntrepriseDto(entreprise);
    }

    public List<PublicOffreDto> getOffresPubliques(Long entrepriseId) {
        entrepriseActive(entrepriseId);

        return offreRepository.findByEntrepriseId(entrepriseId).stream()
                .filter(this::estActive)
                .map(this::versOffreDto)
                .toList();
    }

    private Entreprise entrepriseActive(Long entrepriseId) {
        Entreprise entreprise = entrepriseRepository.findById(entrepriseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Entreprise introuvable."));

        if (!entreprise.isActive()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Entreprise introuvable.");
        }

        return entreprise;
    }

    private boolean estActive(Offre offre) {
        return offre.getStatut() == null || "ACTIVE".equalsIgnoreCase(offre.getStatut());
    }

    private PublicEntrepriseDto versEntrepriseDto(Entreprise entreprise) {
        PublicEntrepriseDto dto = new PublicEntrepriseDto();
        dto.setId(entreprise.getId());
        dto.setNom(entreprise.getNom());
        dto.setLogoUrl(entreprise.getLogoUrl());
        dto.setSecteur(entreprise.getSecteur());
        dto.setSiteWeb(entreprise.getSiteWeb());
        dto.setLocalisation(entreprise.getLocalisation());
        dto.setDescription(entreprise.getDescription());
        dto.setTaille(entreprise.getTaille());
        dto.setAnneeCreation(entreprise.getAnneeCreation());
        dto.setEmployeeCount(entreprise.getEmployeeCount());
        dto.setCoverImageUrl(entreprise.getCoverImageUrl());
        dto.setTechnologies(lireListe(entreprise.getTechnologiesJson()));
        dto.setLinkedinUrl(entreprise.getLinkedinUrl());
        dto.setFacebookUrl(entreprise.getFacebookUrl());
        dto.setInstagramUrl(entreprise.getInstagramUrl());
        dto.setTwitterUrl(entreprise.getTwitterUrl());
        dto.setOffresActivesCount(
                (int) offreRepository.findByEntrepriseId(entreprise.getId()).stream()
                        .filter(this::estActive)
                        .count()
        );
        return dto;
    }

    private PublicOffreDto versOffreDto(Offre offre) {
        PublicOffreDto dto = new PublicOffreDto();
        dto.setId(offre.getId());
        dto.setTitre(offre.getTitre());
        dto.setDescription(offre.getDescription());
        dto.setVille(offre.getVille());
        dto.setTypeContrat(offre.getTypeContrat());
        dto.setModeTravail(offre.getModeTravail());
        dto.setNiveauExperience(offre.getNiveauExperience());
        dto.setExperienceMinAnnees(offre.getExperienceMinAnnees());
        dto.setNiveauEtudes(offre.getNiveauEtudes());
        dto.setSalaireMin(offre.getSalaireMin());
        dto.setSalaireMax(offre.getSalaireMax());
        dto.setDatePublication(offre.getDatePublication());
        dto.setReference(offre.getReference());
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
}
