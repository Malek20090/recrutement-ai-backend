package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.LogoutRequest;
import com.stage.recrutementaibackend.dto.LoginRequest;
import com.stage.recrutementaibackend.dto.LoginResponse;
import com.stage.recrutementaibackend.dto.OAuthExchangeRequest;
import com.stage.recrutementaibackend.dto.RefreshTokenRequest;
import com.stage.recrutementaibackend.dto.RegisterRequest;
import com.stage.recrutementaibackend.dto.RegisterResponse;
import com.stage.recrutementaibackend.service.AuthService;
import com.stage.recrutementaibackend.service.OAuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final OAuthService oAuthService;

    public AuthController(
            AuthService authService,
            OAuthService oAuthService
    ) {
        this.authService = authService;
        this.oAuthService = oAuthService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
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
}
