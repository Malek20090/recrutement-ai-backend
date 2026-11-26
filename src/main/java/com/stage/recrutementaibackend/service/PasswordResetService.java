package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.PasswordResetDtos.ReinitialiserMotDePasseRequest;
import com.stage.recrutementaibackend.entity.PasswordResetToken;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.PasswordResetTokenRepository;
import com.stage.recrutementaibackend.repository.RefreshTokenRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Fonctionnalité ajoutée : mot de passe oublié, par email — le complément
 * naturel de SecuriteService#changerMotDePasse (qui suppose déjà être
 * connecté) maintenant que l'envoi de vrais emails fonctionne (EmailService).
 * <p>
 * Comportement volontairement identique, que l'email corresponde à un
 * compte ou non, pour ne jamais révéler quels emails sont inscrits :
 * {@link #demanderReinitialisation} ne lève jamais d'exception et ne
 * renvoie aucune information exploitable.
 */
@Service
public class PasswordResetService {

    /** Même règle que l'inscription (voir AuthService.STRONG_PASSWORD). */
    private static final Pattern STRONG_PASSWORD = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$"
    );

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenHashService tokenHashService;
    private final EmailService emailService;
    private final long expirationMinutes;
    private final String frontendUrl;

    public PasswordResetService(
            UtilisateurRepository utilisateurRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            TokenHashService tokenHashService,
            EmailService emailService,
            @Value("${app.password-reset.expiration-minutes:30}") long expirationMinutes,
            @Value("${frontend.url}") String frontendUrl
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenHashService = tokenHashService;
        this.emailService = emailService;
        this.expirationMinutes = expirationMinutes;
        this.frontendUrl = frontendUrl;
    }

    @Transactional
    public void demanderReinitialisation(String email) {
        if (email == null || email.isBlank()) {
            return;
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null);

        if (utilisateur == null || !utilisateur.isActif()) {
            // Même comportement (silencieux) qu'un email valide : on ne
            // révèle jamais si le compte existe.
            return;
        }

        // Les anciennes demandes non utilisées sont invalidées : un seul
        // lien de réinitialisation actif à la fois par compte.
        passwordResetTokenRepository.findByUtilisateur_IdAndUsedAtIsNull(utilisateur.getId())
                .forEach(ancien -> ancien.setUsedAt(Instant.now()));

        String tokenValue = tokenHashService.generateOpaqueToken();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUtilisateur(utilisateur);
        resetToken.setTokenHash(tokenHashService.hash(tokenValue));
        resetToken.setExpiresAt(Instant.now().plusSeconds(expirationMinutes * 60));
        passwordResetTokenRepository.save(resetToken);

        String lien = frontendUrl.replaceAll("/$", "")
                + "/reinitialiser-mot-de-passe?token=" + tokenValue;

        emailService.envoyer(
                utilisateur.getEmail(),
                "Réinitialisation de votre mot de passe",
                "Bonjour " + prenomOuVide(utilisateur) + ",\n\n"
                        + "Une demande de réinitialisation de mot de passe a été faite pour votre compte.\n\n"
                        + "Cliquez sur ce lien pour choisir un nouveau mot de passe (valable "
                        + expirationMinutes + " minutes) :\n" + lien + "\n\n"
                        + "Si vous n'êtes pas à l'origine de cette demande, ignorez simplement cet email : "
                        + "votre mot de passe actuel reste inchangé.\n\n"
                        + "— Plateforme de Recrutement IA"
        );
    }

    @Transactional
    public void reinitialiser(ReinitialiserMotDePasseRequest request) {
        if (!request.getNouveauMotDePasse().equals(request.getConfirmationMotDePasse())) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "PASSWORD_MISMATCH",
                    "Les mots de passe ne correspondent pas.",
                    "confirmationMotDePasse"
            );
        }

        if (!STRONG_PASSWORD.matcher(request.getNouveauMotDePasse()).matches()) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "WEAK_PASSWORD",
                    "Le mot de passe doit contenir au moins 8 caracteres, une majuscule, une minuscule et un chiffre.",
                    "nouveauMotDePasse"
            );
        }

        String tokenHash = tokenHashService.hash(request.getToken());
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.BAD_REQUEST,
                        "RESET_TOKEN_INVALID",
                        "Ce lien de reinitialisation est invalide ou a expire."
                ));

        if (!resetToken.isValide()) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "RESET_TOKEN_INVALID",
                    "Ce lien de reinitialisation est invalide ou a expire."
            );
        }

        Utilisateur utilisateur = resetToken.getUtilisateur();
        utilisateur.setMotDePasse(passwordEncoder.encode(request.getNouveauMotDePasse()));
        utilisateur.setDateDernierChangementMdp(LocalDateTime.now());
        utilisateurRepository.save(utilisateur);

        resetToken.setUsedAt(Instant.now());

        // Comme tout vrai service : un mot de passe oublié révoque les
        // sessions actives (un refresh token dérobé avant la réinitialisation
        // ne doit plus permettre de renouveler un accès).
        refreshTokenRepository.findByUtilisateur_IdAndRevokedAtIsNull(utilisateur.getId())
                .forEach(actif -> actif.setRevokedAt(Instant.now()));

        emailService.envoyer(
                utilisateur.getEmail(),
                "Votre mot de passe a été modifié",
                "Bonjour " + prenomOuVide(utilisateur) + ",\n\n"
                        + "Le mot de passe de votre compte vient d'être réinitialisé avec succès. "
                        + "Vous devez vous reconnecter avec votre nouveau mot de passe.\n\n"
                        + "Si vous n'êtes pas à l'origine de ce changement, contactez-nous immédiatement.\n\n"
                        + "— Plateforme de Recrutement IA"
        );
    }

    private String prenomOuVide(Utilisateur utilisateur) {
        return utilisateur.getPrenom() != null ? utilisateur.getPrenom() : "";
    }
}
