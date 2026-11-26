package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.SecuriteDtos.ChangerMotDePasseRequest;
import com.stage.recrutementaibackend.dto.SecuriteDtos.CompteSecuriteResponse;
import com.stage.recrutementaibackend.dto.SecuriteDtos.EvenementConnexionResponse;
import com.stage.recrutementaibackend.entity.LoginHistory;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.LoginHistoryRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Admin > Paramètres > Sécurité — self-service uniquement.
 *
 * Périmètre strictement limité à ce que le backend peut réellement garantir :
 *  - changement de mot de passe, avec vérification de l'ancien ;
 *  - historique de connexion, en relisant la table login_history existante.
 *
 * Aucune fonctionnalité de double authentification ni de gestion des
 * sessions/appareils actifs n'est implémentée ici : il n'existe aucune
 * entité ni mécanisme serveur pour les représenter honnêtement, donc rien
 * n'est inventé côté service — le front affiche ces sections comme
 * "Bientôt disponible".
 */
@Service
public class SecuriteService {

    private static final int HISTORIQUE_LIMITE = 20;

    private final UtilisateurRepository utilisateurRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final PasswordEncoder passwordEncoder;

    public SecuriteService(
            UtilisateurRepository utilisateurRepository,
            LoginHistoryRepository loginHistoryRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public CompteSecuriteResponse getCompteSecurite(Long userId) {
        Utilisateur utilisateur = getUtilisateurOuEchouer(userId);
        return new CompteSecuriteResponse(utilisateur.getDateDernierChangementMdp());
    }

    public void changerMotDePasse(Long userId, ChangerMotDePasseRequest request) {
        Utilisateur utilisateur = getUtilisateurOuEchouer(userId);

        if (!passwordEncoder.matches(request.getMotDePasseActuel(), utilisateur.getMotDePasse())) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "CURRENT_PASSWORD_INVALID",
                    "Mot de passe actuel incorrect.",
                    "motDePasseActuel"
            );
        }

        utilisateur.setMotDePasse(passwordEncoder.encode(request.getNouveauMotDePasse()));
        utilisateur.setDateDernierChangementMdp(LocalDateTime.now());
        utilisateurRepository.save(utilisateur);
    }

    public List<EvenementConnexionResponse> getHistoriqueConnexions(Long userId) {
        return loginHistoryRepository.findByUtilisateurIdOrderByDateConnexionDesc(userId).stream()
                .limit(HISTORIQUE_LIMITE)
                .map(this::versEvenementConnexion)
                .collect(Collectors.toList());
    }

    private EvenementConnexionResponse versEvenementConnexion(LoginHistory evenement) {
        return new EvenementConnexionResponse(
                evenement.getDateConnexion(),
                evenement.isSucces(),
                evenement.getMotifEchec(),
                evenement.getAppareil()
        );
    }

    private Utilisateur getUtilisateurOuEchouer(Long userId) {
        return utilisateurRepository.findById(userId)
                .orElseThrow(
                        () -> new BusinessException(
                                HttpStatus.NOT_FOUND,
                                "USER_NOT_FOUND",
                                "Utilisateur introuvable."
                        )
                );
    }
}
