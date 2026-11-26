package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stage.recrutementaibackend.dto.CvDtos.CertificationDto;
import com.stage.recrutementaibackend.dto.CvDtos.CompetenceCvDto;
import com.stage.recrutementaibackend.dto.CvDtos.CvProfilRequest;
import com.stage.recrutementaibackend.dto.CvDtos.CvProfilResponse;
import com.stage.recrutementaibackend.dto.CvDtos.ExperienceDto;
import com.stage.recrutementaibackend.dto.CvDtos.FormationDto;
import com.stage.recrutementaibackend.dto.CvDtos.LangueDto;
import com.stage.recrutementaibackend.dto.CvDtos.ProjetDto;
import com.stage.recrutementaibackend.entity.CvProfil;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.repository.CvProfilRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CvProfilService {

    private final CvProfilRepository cvProfilRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ObjectMapper objectMapper;

    public CvProfilService(
            CvProfilRepository cvProfilRepository,
            UtilisateurRepository utilisateurRepository,
            ObjectMapper objectMapper
    ) {
        this.cvProfilRepository = cvProfilRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public CvProfilResponse getOrCreate(Long utilisateurId) {
        Utilisateur utilisateur = trouverUtilisateur(utilisateurId);
        CvProfil profil = cvProfilRepository.findByUtilisateurId(utilisateurId)
                .orElseGet(() -> creerProfilVide(utilisateur));

        return toResponse(profil, utilisateur);
    }

    /**
     * Fonctionnalité ajoutée (fiche candidat recruteur) : consultation en
     * lecture seule du CV structuré d'un candidat par un recruteur, sans
     * créer de profil vide si le candidat n'en a jamais rempli un — renvoie
     * null dans ce cas plutôt que d'inventer un CV, voir
     * CandidatService#getDetail.
     */
    @Transactional(readOnly = true)
    public CvProfilResponse getByUtilisateurId(Long utilisateurId) {
        return cvProfilRepository.findByUtilisateurId(utilisateurId)
                .map(profil -> toResponse(profil, trouverUtilisateur(utilisateurId)))
                .orElse(null);
    }

    @Transactional
    public CvProfilResponse enregistrer(
            Long utilisateurId,
            CvProfilRequest request
    ) {
        Utilisateur utilisateur = trouverUtilisateur(utilisateurId);
        CvProfil profil = cvProfilRepository.findByUtilisateurId(utilisateurId)
                .orElseGet(() -> creerProfilVide(utilisateur));

        profil.setTitreProfessionnel(request.getTitreProfessionnel());
        profil.setLocalisation(request.getLocalisation());
        profil.setDateNaissance(request.getDateNaissance());
        profil.setLinkedin(request.getLinkedin());
        profil.setGithub(request.getGithub());
        profil.setaPropos(request.getaPropos());

        if (request.getPhotoDataUrl() != null) {
            profil.setPhotoDataUrl(request.getPhotoDataUrl());
        }

        profil.setExperiencesJson(ecrireJson(request.getExperiences()));
        profil.setFormationsJson(ecrireJson(request.getFormations()));
        profil.setCompetencesJson(ecrireJson(request.getCompetences()));
        profil.setCompetencesHumainesJson(ecrireJson(request.getCompetencesHumaines()));
        profil.setProjetsJson(ecrireJson(request.getProjets()));
        profil.setLanguesJson(ecrireJson(request.getLangues()));
        profil.setInteretsJson(ecrireJson(request.getInterets()));
        profil.setCertificationsJson(ecrireJson(request.getCertifications()));
        profil.setPermisConduire(request.getPermisConduire());
        profil.setDisponibilite(request.getDisponibilite());

        CvProfil sauvegarde = cvProfilRepository.save(profil);
        return toResponse(sauvegarde, utilisateur);
    }

    private Utilisateur trouverUtilisateur(Long utilisateurId) {
        return utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException(
                        "Utilisateur introuvable avec l'id : " + utilisateurId
                ));
    }

    private CvProfil creerProfilVide(Utilisateur utilisateur) {
        CvProfil profil = new CvProfil();
        profil.setUtilisateur(utilisateur);
        return cvProfilRepository.save(profil);
    }

    private CvProfilResponse toResponse(
            CvProfil profil,
            Utilisateur utilisateur
    ) {
        CvProfilResponse response = new CvProfilResponse();
        response.setId(profil.getId());
        response.setPrenom(utilisateur.getPrenom());
        response.setNom(utilisateur.getNom());
        response.setEmail(utilisateur.getEmail());
        response.setTelephone(utilisateur.getTelephone());
        response.setTitreProfessionnel(profil.getTitreProfessionnel());
        response.setLocalisation(profil.getLocalisation());
        response.setDateNaissance(profil.getDateNaissance());
        response.setLinkedin(profil.getLinkedin());
        response.setGithub(profil.getGithub());
        response.setaPropos(profil.getaPropos());
        response.setPhotoDataUrl(profil.getPhotoDataUrl());
        response.setExperiences(lireJson(profil.getExperiencesJson(), ExperienceDto[].class));
        response.setFormations(lireJson(profil.getFormationsJson(), FormationDto[].class));
        response.setCompetences(lireJson(profil.getCompetencesJson(), CompetenceCvDto[].class));
        response.setCompetencesHumaines(lireJson(profil.getCompetencesHumainesJson(), String[].class));
        response.setProjets(lireJson(profil.getProjetsJson(), ProjetDto[].class));
        response.setLangues(lireJson(profil.getLanguesJson(), LangueDto[].class));
        response.setInterets(lireJson(profil.getInteretsJson(), String[].class));
        response.setCertifications(lireJson(profil.getCertificationsJson(), CertificationDto[].class));
        response.setPermisConduire(profil.getPermisConduire());
        response.setDisponibilite(profil.getDisponibilite());
        return response;
    }

    private String ecrireJson(Object value) {
        if (value == null) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Impossible de serialiser le CV.", exception);
        }
    }

    private <T> List<T> lireJson(
            String json,
            Class<T[]> arrayType
    ) {
        if (json == null || json.isBlank()) {
            return List.of();
        }

        try {
            return List.of(objectMapper.readValue(json, arrayType));
        } catch (JsonProcessingException exception) {
            return List.of();
        }
    }
}
