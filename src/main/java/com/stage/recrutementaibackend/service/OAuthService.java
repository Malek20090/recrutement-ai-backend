package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.LoginResponse;
import com.stage.recrutementaibackend.entity.*;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.OAuthAccountRepository;
import com.stage.recrutementaibackend.repository.OAuthTemporaryCodeRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
public class OAuthService {

    private final OAuthAccountRepository oAuthAccountRepository;
    private final OAuthTemporaryCodeRepository temporaryCodeRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenHashService tokenHashService;
    private final AuthService authService;
    private final CandidatService candidatService;

    public OAuthService(
            OAuthAccountRepository oAuthAccountRepository,
            OAuthTemporaryCodeRepository temporaryCodeRepository,
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            TokenHashService tokenHashService,
            AuthService authService,
            CandidatService candidatService
    ) {
        this.oAuthAccountRepository = oAuthAccountRepository;
        this.temporaryCodeRepository = temporaryCodeRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenHashService = tokenHashService;
        this.authService = authService;
        this.candidatService = candidatService;
    }

    @Transactional
    public String handleOAuthSuccess(
            String registrationId,
            OAuth2User principal
    ) {
        NormalizedOAuthUser user = normalize(registrationId, principal);
        Utilisateur utilisateur = findOrCreateUser(user);
        linkOAuthAccount(user, utilisateur);

        String code = tokenHashService.generateOpaqueToken();
        OAuthTemporaryCode temporaryCode = new OAuthTemporaryCode();
        temporaryCode.setUtilisateur(utilisateur);
        temporaryCode.setCodeHash(tokenHashService.hash(code));
        temporaryCode.setExpiresAt(Instant.now().plusSeconds(120));
        temporaryCodeRepository.save(temporaryCode);
        return code;
    }

    @Transactional
    public LoginResponse exchange(String code) {
        OAuthTemporaryCode temporaryCode = temporaryCodeRepository.findByCodeHash(tokenHashService.hash(code))
                .orElseThrow(() -> invalidCode("Code OAuth invalide."));

        if (temporaryCode.getConsumedAt() != null) {
            throw invalidCode("Code OAuth deja consomme.");
        }
        if (temporaryCode.getExpiresAt().isBefore(Instant.now())) {
            throw invalidCode("Code OAuth expire.");
        }

        temporaryCode.setConsumedAt(Instant.now());
        return authService.issueTokens(temporaryCode.getUtilisateur());
    }

    private Utilisateur findOrCreateUser(NormalizedOAuthUser oauthUser) {
        return utilisateurRepository.findByEmailIgnoreCase(oauthUser.email())
                .orElseGet(() -> {
                    Utilisateur utilisateur = new Utilisateur();
                    utilisateur.setEmail(oauthUser.email());
                    utilisateur.setPrenom(blankFallback(oauthUser.firstName(), "Utilisateur"));
                    utilisateur.setNom(blankFallback(oauthUser.lastName(), oauthUser.provider().name()));
                    utilisateur.setRole(Role.CANDIDAT);
                    utilisateur.setActif(true);
                    utilisateur.setMotDePasse(passwordEncoder.encode(tokenHashService.generateOpaqueToken()));
                    Utilisateur saved = utilisateurRepository.save(utilisateur);
                    candidatService.ensureCandidatForUtilisateur(saved);
                    return saved;
                });
    }

    private void linkOAuthAccount(
            NormalizedOAuthUser oauthUser,
            Utilisateur utilisateur
    ) {
        OAuthAccount account = oAuthAccountRepository
                .findByProviderAndProviderUserId(oauthUser.provider(), oauthUser.providerUserId())
                .orElseGet(OAuthAccount::new);
        account.setUtilisateur(utilisateur);
        account.setProvider(oauthUser.provider());
        account.setProviderUserId(oauthUser.providerUserId());
        account.setEmail(oauthUser.email());
        account.setAvatarUrl(oauthUser.avatarUrl());
        oAuthAccountRepository.save(account);
    }

    private NormalizedOAuthUser normalize(
            String registrationId,
            OAuth2User principal
    ) {
        AuthProvider provider = AuthProvider.valueOf(registrationId.toUpperCase(Locale.ROOT));
        String providerUserId = stringAttribute(principal, "sub");
        if (provider == AuthProvider.FACEBOOK) {
            providerUserId = stringAttribute(principal, "id");
        }

        String email = stringAttribute(principal, "email");
        if (email == null || email.isBlank()) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "OAUTH_EMAIL_MISSING",
                    "Le fournisseur OAuth n'a pas retourne d'email."
            );
        }

        if (provider == AuthProvider.GOOGLE) {
            Object emailVerified = principal.getAttribute("email_verified");
            if (Boolean.FALSE.equals(emailVerified)) {
                throw new BusinessException(
                        HttpStatus.BAD_REQUEST,
                        "OAUTH_EMAIL_UNVERIFIED",
                        "L'email Google n'est pas verifie."
                );
            }
        }

        return new NormalizedOAuthUser(
                provider,
                providerUserId,
                email.trim().toLowerCase(Locale.ROOT),
                stringAttribute(principal, "given_name"),
                stringAttribute(principal, "family_name"),
                stringAttribute(principal, "picture")
        );
    }

    private String stringAttribute(
            OAuth2User principal,
            String key
    ) {
        Object value = principal.getAttribute(key);
        return value == null ? null : String.valueOf(value);
    }

    private String blankFallback(
            String value,
            String fallback
    ) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private BusinessException invalidCode(String message) {
        return new BusinessException(
                HttpStatus.UNAUTHORIZED,
                "OAUTH_CODE_INVALID",
                message,
                "code"
        );
    }

    public record NormalizedOAuthUser(
            AuthProvider provider,
            String providerUserId,
            String email,
            String firstName,
            String lastName,
            String avatarUrl
    ) {
    }
}
