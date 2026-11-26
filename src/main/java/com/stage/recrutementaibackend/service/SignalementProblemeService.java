package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.SignalementProblemeDtos.SignalementProblemeRequest;
import com.stage.recrutementaibackend.dto.SignalementProblemeDtos.SignalementProblemeResponse;
import com.stage.recrutementaibackend.entity.SignalementProbleme;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.SignalementProblemeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

/**
 * Fonctionnalité ajoutée : "Signaler un problème". Se limite à la
 * persistance réelle du signalement du candidat — aucun système de
 * traitement/notification support n'existe encore dans ce projet, donc le
 * statut reste "NOUVEAU" jusqu'à un éventuel traitement manuel en base.
 */
@Service
public class SignalementProblemeService {

    private static final Set<String> CATEGORIES_VALIDES = Set.of(
            "BUG", "CONTENU_INAPPROPRIE", "PROBLEME_TECHNIQUE", "SUGGESTION", "AUTRE"
    );
    private static final int SUJET_MAX = 150;
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final SignalementProblemeRepository signalementProblemeRepository;

    public SignalementProblemeService(SignalementProblemeRepository signalementProblemeRepository) {
        this.signalementProblemeRepository = signalementProblemeRepository;
    }

    public SignalementProblemeResponse creerSignalement(Authentication authentication, SignalementProblemeRequest request) {
        String sujet = request.getSujet() != null ? request.getSujet().trim() : "";
        String description = request.getDescription() != null ? request.getDescription().trim() : "";

        if (sujet.isEmpty() || description.isEmpty()) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "SIGNALEMENT_INVALIDE",
                    "Le sujet et la description sont obligatoires."
            );
        }

        SignalementProbleme signalement = new SignalementProbleme();
        signalement.setUtilisateurId(utilisateurId(authentication));
        signalement.setCategorie(categorieValide(request.getCategorie()));
        signalement.setSujet(sujet.length() > SUJET_MAX ? sujet.substring(0, SUJET_MAX) : sujet);
        signalement.setDescription(description);
        signalement.setPageConcernee(videVersNull(request.getPageConcernee()));

        return versReponse(signalementProblemeRepository.save(signalement));
    }

    @Transactional(readOnly = true)
    public List<SignalementProblemeResponse> getMesSignalements(Authentication authentication) {
        return signalementProblemeRepository
                .findByUtilisateurIdOrderByDateCreationDesc(utilisateurId(authentication))
                .stream()
                .map(this::versReponse)
                .toList();
    }

    private Long utilisateurId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }

    private String categorieValide(String categorie) {
        return categorie != null && CATEGORIES_VALIDES.contains(categorie.toUpperCase())
                ? categorie.toUpperCase()
                : "AUTRE";
    }

    private String videVersNull(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }

    private SignalementProblemeResponse versReponse(SignalementProbleme signalement) {
        SignalementProblemeResponse reponse = new SignalementProblemeResponse();
        reponse.setId(signalement.getId());
        reponse.setCategorie(signalement.getCategorie());
        reponse.setSujet(signalement.getSujet());
        reponse.setDescription(signalement.getDescription());
        reponse.setPageConcernee(signalement.getPageConcernee());
        reponse.setStatut(signalement.getStatut());
        reponse.setDateCreation(
                signalement.getDateCreation() != null ? signalement.getDateCreation().format(FORMAT_DATE) : null
        );
        return reponse;
    }
}
