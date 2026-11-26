package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.LoginRequest;
import com.stage.recrutementaibackend.dto.LoginResponse;
import com.stage.recrutementaibackend.dto.RegisterRequest;
import com.stage.recrutementaibackend.dto.RegisterResponse;
import com.stage.recrutementaibackend.entity.RefreshToken;
import com.stage.recrutementaibackend.entity.Role;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.RefreshTokenRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Pattern STRONG_PASSWORD = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$"
    );

    private final UtilisateurRepository utilisateurRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenHashService tokenHashService;
    private final CaptchaService captchaService;
    private final CandidatService candidatService;
    private final SecurityAuditService securityAuditService;
    private final long refreshExpirationMillis;

    public AuthService(
            UtilisateurRepository utilisateurRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            TokenHashService tokenHashService,
            CaptchaService captchaService,
            CandidatService candidatService,
            SecurityAuditService securityAuditService,
            @Value("${jwt.refresh-expiration}") long refreshExpirationMillis
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenHashService = tokenHashService;
        this.captchaService = captchaService;
        this.candidatService = candidatService;
        this.securityAuditService = securityAuditService;
        this.refreshExpirationMillis = refreshExpirationMillis;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        validateRegisterRequest(request);
        captchaService.verifyRegisterToken(request.getCaptchaToken());

        String normalizedEmail = normalizeEmail(request.getEmail());
        if (utilisateurRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "EMAIL_ALREADY_USED",
                    "Cette adresse email est deja utilisee.",
                    "email"
            );
        }

        Role role = parseRole(request.getRole());
        if (role == Role.ADMIN) {
            throw new BusinessException(
                    HttpStatus.FORBIDDEN,
                    "ROLE_FORBIDDEN",
                    "Le role ADMIN est interdit a l'inscription publique.",
                    "role"
            );
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPrenom(request.getFirstName().trim());
        utilisateur.setNom(request.getLastName().trim());
        utilisateur.setEmail(normalizedEmail);
        utilisateur.setTelephone(blankToNull(request.getPhone()));
        utilisateur.setRole(role);
        utilisateur.setActif(true);
        utilisateur.setMotDePasse(passwordEncoder.encode(request.getPassword()));

        Utilisateur saved = utilisateurRepository.save(utilisateur);

        if (role == Role.CANDIDAT) {
            candidatService.ensureCandidatForUtilisateur(saved);
        }

        return new RegisterResponse(
                saved.getId(),
                saved.getEmail(),
                saved.getRole(),
                "Compte cree avec succes",
                false
        );
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        return login(request, null, null);
    }

    /**
     * Fonctionnalité ajoutée (détection d'activité inhabituelle) : trace
     * chaque tentative de connexion, réussie ou échouée, dans
     * SecurityAuditService#enregistrerConnexion — sans jamais modifier le
     * comportement ni les exceptions levées à l'identique de l'implémentation
     * d'origine.
     */
    @Transactional
    public LoginResponse login(LoginRequest request, String ip, String userAgent) {
        captchaService.verifyRegisterToken(request.getCaptchaToken());

        String normalizedEmail = normalizeEmail(request.getEmail());
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null);

        if (utilisateur == null) {
            securityAuditService.enregistrerConnexion(null, normalizedEmail, false, "EMAIL_INCONNU", ip, userAgent);
            throw new BadCredentialsException("Bad credentials");
        }

        if (!utilisateur.isActif()) {
            securityAuditService.enregistrerConnexion(
                    utilisateur.getId(), normalizedEmail, false, "COMPTE_INACTIF", ip, userAgent
            );
            throw new BusinessException(
                    HttpStatus.FORBIDDEN,
                    "ACCOUNT_BLOCKED",
                    "Compte utilisateur bloque ou inactif."
            );
        }

        if (!passwordEncoder.matches(request.getMotDePasse(), utilisateur.getMotDePasse())) {
            securityAuditService.enregistrerConnexion(
                    utilisateur.getId(), normalizedEmail, false, "MOT_DE_PASSE_INVALIDE", ip, userAgent
            );
            throw new BadCredentialsException("Bad credentials");
        }

        securityAuditService.enregistrerConnexion(utilisateur.getId(), normalizedEmail, true, null, ip, userAgent);
        return issueTokens(utilisateur);
    }

    @Transactional
    public LoginResponse refresh(String refreshTokenValue) {
        String tokenHash = tokenHashService.hash(refreshTokenValue);
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.UNAUTHORIZED,
                        "REFRESH_TOKEN_INVALID",
                        "Refresh token invalide."
                ));

        if (!refreshToken.isActive()) {
            throw new BusinessException(
                    HttpStatus.UNAUTHORIZED,
                    "REFRESH_TOKEN_INVALID",
                    "Refresh token invalide."
            );
        }

        refreshToken.setRevokedAt(Instant.now());
        return issueTokens(refreshToken.getUtilisateur());
    }

    @Transactional
    public void logout(String refreshTokenValue) {
        if (refreshTokenValue == null || refreshTokenValue.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(tokenHashService.hash(refreshTokenValue))
                .ifPresent(token -> token.setRevokedAt(Instant.now()));
    }

    @Transactional
    public LoginResponse issueTokens(Utilisateur utilisateur) {
        String accessToken = jwtService.generateAccessToken(utilisateur);
        String refreshTokenValue = tokenHashService.generateOpaqueToken();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUtilisateur(utilisateur);
        refreshToken.setTokenHash(tokenHashService.hash(refreshTokenValue));
        refreshToken.setExpiresAt(Instant.now().plusMillis(refreshExpirationMillis));
        refreshTokenRepository.save(refreshToken);

        return new LoginResponse(utilisateur, accessToken, refreshTokenValue);
    }

    public String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private void validateRegisterRequest(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "PASSWORD_MISMATCH",
                    "Les mots de passe ne correspondent pas.",
                    "confirmPassword"
            );
        }
        if (!STRONG_PASSWORD.matcher(request.getPassword()).matches()) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "WEAK_PASSWORD",
                    "Le mot de passe doit contenir au moins 8 caracteres, une majuscule, une minuscule et un chiffre.",
                    "password"
            );
        }
    }

    private Role parseRole(String value) {
        try {
            return Role.fromPublicValue(value);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "ROLE_INVALID",
                    exception.getMessage(),
                    "role"
            );
        }
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
