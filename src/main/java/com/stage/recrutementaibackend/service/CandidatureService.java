package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.entity.Offre;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.OffreRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CandidatureService {

    private final CandidatureRepository candidatureRepository;
    private final CandidatRepository candidatRepository;
    private final OffreRepository offreRepository;

    public CandidatureService(
            CandidatureRepository candidatureRepository,
            CandidatRepository candidatRepository,
            OffreRepository offreRepository
    ) {
        this.candidatureRepository = candidatureRepository;
        this.candidatRepository = candidatRepository;
        this.offreRepository = offreRepository;
    }

    public List<Candidature> getAllCandidatures() {
        return candidatureRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Candidature getCandidatureById(Long id) {
        return candidatureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable avec l'id : " + id
                ));
    }

    public Candidature ajouterCandidature(Candidature candidature, Authentication authentication) {
        if (authentication != null && estRoleCandidat(authentication)) {
            Long utilisateurId = Long.parseLong(authentication.getName());
            Candidat candidatCourant = candidatRepository.findByUtilisateurId(utilisateurId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Profil candidat introuvable pour cet utilisateur."
                    ));
            candidature.setCandidat(candidatCourant);
        }

        rattacherRelations(candidature);

        if (candidature.getCandidat() != null && candidature.getOffre() != null) {
            boolean dejaPostule = candidatureRepository.findByCandidatId(candidature.getCandidat().getId())
                    .stream()
                    .anyMatch(existante -> existante.getOffre() != null
                            && existante.getOffre().getId().equals(candidature.getOffre().getId()));

            if (dejaPostule) {
                throw new BusinessException(
                        HttpStatus.CONFLICT,
                        "CANDIDATURE_EXISTANTE",
                        "Vous avez déjà postulé à cette offre."
                );
            }
        }

        if (candidature.getDateCandidature() == null ||
                candidature.getDateCandidature().isBlank()) {
            candidature.setDateCandidature(LocalDate.now().toString());
        }

        if (candidature.getStatut() == null || candidature.getStatut().isBlank()) {
            candidature.setStatut("NOUVELLE");
        }

        return candidatureRepository.save(candidature);
    }

    public Candidature modifierCandidature(
            Long id,
            Candidature candidatureModifiee
    ) {
        Candidature candidatureExistante = getCandidatureById(id);

        candidatureExistante.setCandidat(candidatureModifiee.getCandidat());
        candidatureExistante.setOffre(candidatureModifiee.getOffre());
        candidatureExistante.setDateCandidature(
                candidatureModifiee.getDateCandidature()
        );
        candidatureExistante.setStatut(candidatureModifiee.getStatut());

        rattacherRelations(candidatureExistante);

        return candidatureRepository.save(candidatureExistante);
    }

    public Candidature modifierStatut(Long id, String statut) {
        if (statut == null || statut.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le champ statut est obligatoire"
            );
        }

        Candidature candidature = getCandidatureById(id);
        candidature.setStatut(statut);

        return candidatureRepository.save(candidature);
    }

    @Transactional(readOnly = true)
    public List<Candidature> getCandidaturesParCandidat(Long candidatId) {
        return candidatureRepository.findByCandidatId(candidatId);
    }

    @Transactional(readOnly = true)
    public List<Candidature> getCandidaturesParOffre(Long offreId) {
        return candidatureRepository.findByOffreId(offreId);
    }

    @Transactional(readOnly = true)
    public List<Candidature> rechercherParStatut(String statut) {
        return candidatureRepository.findByStatutContainingIgnoreCase(statut);
    }

    public void supprimerCandidature(Long id) {
        if (!candidatureRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Candidature introuvable avec l'id : " + id
            );
        }

        candidatureRepository.deleteById(id);
    }

    private boolean estRoleCandidat(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(autorite -> "ROLE_CANDIDAT".equals(autorite.getAuthority()));
    }

    private void rattacherRelations(Candidature candidature) {
        if (candidature.getCandidat() != null &&
                candidature.getCandidat().getId() != null) {
            Long candidatId = candidature.getCandidat().getId();
            Candidat candidat = candidatRepository.findById(
                    candidatId
            ).orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Candidat introuvable avec l'id : " + candidatId
            ));
            candidature.setCandidat(candidat);
        }

        if (candidature.getOffre() != null &&
                candidature.getOffre().getId() != null) {
            Long offreId = candidature.getOffre().getId();
            Offre offre = offreRepository.findById(
                    offreId
            ).orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Offre introuvable avec l'id : " + offreId
            ));
            candidature.setOffre(offre);
        }
    }
}
