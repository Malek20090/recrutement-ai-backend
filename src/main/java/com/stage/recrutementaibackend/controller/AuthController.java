package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.LogoutRequest;
import com.stage.recrutementaibackend.dto.LoginRequest;
import com.stage.recrutementaibackend.dto.LoginResponse;
import com.stage.recrutementaibackend.dto.OAuthExchangeRequest;
import com.stage.recrutementaibackend.dto.PasswordResetDtos.DemanderReinitialisationRequest;
import com.stage.recrutementaibackend.dto.PasswordResetDtos.ReinitialiserMotDePasseRequest;
import com.stage.recrutementaibackend.dto.RefreshTokenRequest;
import com.stage.recrutementaibackend.dto.RegisterRequest;
import com.stage.recrutementaibackend.dto.RegisterResponse;
import com.stage.recrutementaibackend.service.AuthService;
import com.stage.recrutementaibackend.service.OAuthService;
import com.stage.recrutementaibackend.service.PasswordResetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final OAuthService oAuthService;
    private final PasswordResetService passwordResetService;

    public AuthController(
            AuthService authService,
            OAuthService oAuthService,
            PasswordResetService passwordResetService
    ) {
        this.authService = authService;
        this.oAuthService = oAuthService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        return authService.login(request, adresseIp(servletRequest), servletRequest.getHeader("User-Agent"));
    }

    /**
     * Fonctionnalité ajoutée (détection d'activité inhabituelle) : adresse IP
     * du client, en tenant compte d'un éventuel en-tête X-Forwarded-For posé
     * par un proxy/load-balancer en amont. Ne fait aucune géolocalisation ;
     * l'IP elle-même n'est jamais journalisée en clair (voir SecurityAuditService).
     */
    private String adresseIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @PostMapping("/refresh")
    public LoginResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request.getRefreshToken());
    }

    @PostMapping("/oauth/exchange")
    public LoginResponse exchangeOAuthCode(@Valid @RequestBody OAuthExchangeRequest request) {
        return oAuthService.exchange(request.getCode());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestBody(required = false) LogoutRequest request) {
        if (request != null) {
            authService.logout(request.getRefreshToken());
        }
    }

    /**
     * Fonctionnalité ajoutée : mot de passe oublié. Répond toujours 204,
     * qu'un compte corresponde à l'email ou non, pour ne jamais révéler quels
     * emails sont inscrits (voir PasswordResetService).
     */
    @PostMapping("/mot-de-passe-oublie")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void demanderReinitialisation(@Valid @RequestBody DemanderReinitialisationRequest request) {
        passwordResetService.demanderReinitialisation(request.getEmail());
    }

    @PostMapping("/reinitialiser-mot-de-passe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reinitialiserMotDePasse(@Valid @RequestBody ReinitialiserMotDePasseRequest request) {
        passwordResetService.reinitialiser(request);
    }
}
