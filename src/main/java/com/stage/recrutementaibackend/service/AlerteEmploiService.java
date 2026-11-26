package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.AlerteEmploiDtos.AlerteEmploiRequest;
import com.stage.recrutementaibackend.dto.AlerteEmploiDtos.AlerteEmploiResponse;
import com.stage.recrutementaibackend.entity.AlerteEmploi;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.AlerteEmploiRepository;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

/**
 * Fonctionnalité ajoutée (refonte page détail offre candidat, carte
 * "Recevez des offres similaires"). Se limite à la persistance de la
 * préférence d'alerte du candidat connecté — aucun envoi programmé n'existe
 * dans ce projet pour l'instant, donc on ne prétend pas en déclencher un.
 */
@Service
public class AlerteEmploiService {

    private static final Set<String> FREQUENCES_VALIDES = Set.of("IMMEDIATE", "QUOTIDIENNE", "HEBDOMADAIRE");
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final AlerteEmploiRepository alerteEmploiRepository;
    private final CandidatRepository candidatRepository;

    public AlerteEmploiService(
            AlerteEmploiRepository alerteEmploiRepository,
            CandidatRepository candidatRepository
    ) {
        this.alerteEmploiRepository = alerteEmploiRepository;
        this.candidatRepository = candidatRepository;
    }

    public AlerteEmploiResponse creerAlerte(Authentication authentication, AlerteEmploiRequest request) {
        Candidat candidat = trouverCandidat(authentication);

        AlerteEmploi alerte = new AlerteEmploi();
        alerte.setCandidatId(candidat.getId());
        alerte.setMotCle(videVersNull(request.getMotCle()));
        alerte.setLocalisation(videVersNull(request.getLocalisation()));
        alerte.setTypeContrat(videVersNull(request.getTypeContrat()));
        alerte.setTeletravail(request.isTeletravail());
        alerte.setFrequence(
                request.getFrequence() != null && FREQUENCES_VALIDES.contains(request.getFrequence().toUpperCase())
                        ? request.getFrequence().toUpperCase()
                        : "QUOTIDIENNE"
        );

        return versReponse(alerteEmploiRepository.save(alerte));
    }

    @Transactional(readOnly = true)
    public List<AlerteEmploiResponse> getMesAlertes(Authentication authentication) {
        Candidat candidat = trouverCandidat(authentication);

        return alerteEmploiRepository.findByCandidatIdOrderByDateCreationDesc(candidat.getId())
                .stream()
                .map(this::versReponse)
                .toList();
    }

    public void supprimerAlerte(Authentication authentication, Long id) {
        Candidat candidat = trouverCandidat(authentication);

        AlerteEmploi alerte = alerteEmploiRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alerte introuvable."));

        if (!alerte.getCandidatId().equals(candidat.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé à cette alerte.");
        }

        alerteEmploiRepository.deleteById(id);
    }

    private Candidat trouverCandidat(Authentication authentication) {
        Long utilisateurId = Long.parseLong(authentication.getName());
        return candidatRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "CANDIDAT_INTROUVABLE",
                        "Profil candidat introuvable pour cet utilisateur."
                ));
    }

    private String videVersNull(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }

    private AlerteEmploiResponse versReponse(AlerteEmploi alerte) {
        AlerteEmploiResponse reponse = new AlerteEmploiResponse();
        reponse.setId(alerte.getId());
        reponse.setMotCle(alerte.getMotCle());
        reponse.setLocalisation(alerte.getLocalisation());
        reponse.setTypeContrat(alerte.getTypeContrat());
        reponse.setTeletravail(alerte.isTeletravail());
        reponse.setFrequence(alerte.getFrequence());
        reponse.setDateCreation(alerte.getDateCreation() != null ? alerte.getDateCreation().format(FORMAT_DATE) : null);
        return reponse;
    }
}
