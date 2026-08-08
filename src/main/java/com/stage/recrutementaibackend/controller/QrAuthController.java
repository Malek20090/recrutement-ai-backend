package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.LoginResponse;
import com.stage.recrutementaibackend.dto.QrAuthDtos;
import com.stage.recrutementaibackend.service.QrAuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/qr/sessions")
public class QrAuthController {

    private final QrAuthService qrAuthService;

    public QrAuthController(QrAuthService qrAuthService) {
        this.qrAuthService = qrAuthService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QrAuthDtos.SessionResponse createSession() {
        return qrAuthService.createSession();
    }

    @GetMapping("/{sessionId}")
    public QrAuthDtos.SessionResponse getStatus(@PathVariable String sessionId) {
        return qrAuthService.getStatus(sessionId);
    }

    @PostMapping("/{sessionId}/approve")
    public QrAuthDtos.SessionResponse approve(
            @PathVariable String sessionId,
            @RequestBody QrAuthDtos.TokenRequest request,
            Authentication authentication
    ) {
        return qrAuthService.approve(sessionId, request.getToken(), authentication.getName());
    }

    @PostMapping("/{sessionId}/exchange")
    public LoginResponse exchange(
            @PathVariable String sessionId,
            @RequestBody QrAuthDtos.TokenRequest request
    ) {
        return qrAuthService.exchange(sessionId, request.getToken());
    }

    @DeleteMapping("/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reject(@PathVariable String sessionId) {
        qrAuthService.reject(sessionId);
    }
}
