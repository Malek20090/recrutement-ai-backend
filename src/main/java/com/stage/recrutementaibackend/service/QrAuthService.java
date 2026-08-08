package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.LoginResponse;
import com.stage.recrutementaibackend.dto.QrAuthDtos;
import com.stage.recrutementaibackend.entity.QrAuthSession;
import com.stage.recrutementaibackend.entity.QrAuthStatus;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.QrAuthSessionRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;

@Service
public class QrAuthService {

    private final QrAuthSessionRepository qrAuthSessionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final TokenHashService tokenHashService;
    private final AuthService authService;
    private final String frontendUrl;

    public QrAuthService(
            QrAuthSessionRepository qrAuthSessionRepository,
            UtilisateurRepository utilisateurRepository,
            TokenHashService tokenHashService,
            AuthService authService,
            @Value("${frontend.url}") String frontendUrl
    ) {
        this.qrAuthSessionRepository = qrAuthSessionRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.tokenHashService = tokenHashService;
        this.authService = authService;
        this.frontendUrl = frontendUrl;
    }

    @Transactional
    public QrAuthDtos.SessionResponse createSession() {
        String sessionId = tokenHashService.generateOpaqueToken();
        String token = tokenHashService.generateOpaqueToken();

        QrAuthSession session = new QrAuthSession();
        session.setSessionId(sessionId);
        session.setTokenHash(tokenHashService.hash(token));
        session.setExpiresAt(Instant.now().plusSeconds(180));
        qrAuthSessionRepository.save(session);

        return toResponse(session, token);
    }

    @Transactional
    public QrAuthDtos.SessionResponse getStatus(String sessionId) {
        QrAuthSession session = getSession(sessionId);
        markExpiredIfNeeded(session);
        return toResponse(session, null);
    }

    @Transactional
    public QrAuthDtos.SessionResponse approve(
            String sessionId,
            String token,
            String authenticatedUserId
    ) {
        QrAuthSession session = getSession(sessionId);
        validateToken(session, token);
        markExpiredIfNeeded(session);
        if (session.getStatus() != QrAuthStatus.PENDING) {
            throw invalidSession("La session QR ne peut pas etre approuvee.");
        }

        Utilisateur utilisateur = utilisateurRepository.findById(Long.valueOf(authenticatedUserId))
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "USER_NOT_FOUND",
                        "Utilisateur introuvable."
                ));
        session.setStatus(QrAuthStatus.APPROVED);
        session.setApprovedAt(Instant.now());
        session.setApprovedBy(utilisateur);
        return toResponse(session, null);
    }

    @Transactional
    public LoginResponse exchange(
            String sessionId,
            String token
    ) {
        QrAuthSession session = getSession(sessionId);
        validateToken(session, token);
        markExpiredIfNeeded(session);
        if (session.getStatus() != QrAuthStatus.APPROVED || session.getApprovedBy() == null) {
            throw invalidSession("La session QR n'est pas approuvee.");
        }
        session.setStatus(QrAuthStatus.CONSUMED);
        session.setConsumedAt(Instant.now());
        return authService.issueTokens(session.getApprovedBy());
    }

    @Transactional
    public void reject(String sessionId) {
        QrAuthSession session = getSession(sessionId);
        if (session.getStatus() == QrAuthStatus.PENDING) {
            session.setStatus(QrAuthStatus.REJECTED);
        }
    }

    private QrAuthSession getSession(String sessionId) {
        return qrAuthSessionRepository.findBySessionId(sessionId)
                .orElseThrow(() -> invalidSession("Session QR introuvable."));
    }

    private void markExpiredIfNeeded(QrAuthSession session) {
        if ((session.getStatus() == QrAuthStatus.PENDING || session.getStatus() == QrAuthStatus.APPROVED)
                && session.getExpiresAt().isBefore(Instant.now())) {
            session.setStatus(QrAuthStatus.EXPIRED);
        }
    }

    private void validateToken(
            QrAuthSession session,
            String token
    ) {
        if (token == null || token.isBlank()
                || !session.getTokenHash().equals(tokenHashService.hash(token))) {
            throw invalidSession("Token QR invalide.");
        }
    }

    private QrAuthDtos.SessionResponse toResponse(
            QrAuthSession session,
            String token
    ) {
        String url = null;
        if (token != null) {
            url = UriComponentsBuilder
                    .fromUriString(frontendUrl + "/qr-auth")
                    .queryParam("sessionId", session.getSessionId())
                    .queryParam("token", token)
                    .build()
                    .toUriString();
        }
        return new QrAuthDtos.SessionResponse(
                session.getSessionId(),
                session.getStatus(),
                url,
                session.getExpiresAt()
        );
    }

    private BusinessException invalidSession(String message) {
        return new BusinessException(
                HttpStatus.BAD_REQUEST,
                "QR_SESSION_INVALID",
                message
        );
    }
}
