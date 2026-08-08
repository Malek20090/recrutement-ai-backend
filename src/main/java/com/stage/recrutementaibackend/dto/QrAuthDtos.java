package com.stage.recrutementaibackend.dto;

import com.stage.recrutementaibackend.entity.QrAuthStatus;

import java.time.Instant;

public final class QrAuthDtos {

    private QrAuthDtos() {
    }

    public static class SessionResponse {
        private String sessionId;
        private QrAuthStatus status;
        private String qrCodeUrl;
        private Instant expiresAt;

        public SessionResponse() {
        }

        public SessionResponse(
                String sessionId,
                QrAuthStatus status,
                String qrCodeUrl,
                Instant expiresAt
        ) {
            this.sessionId = sessionId;
            this.status = status;
            this.qrCodeUrl = qrCodeUrl;
            this.expiresAt = expiresAt;
        }

        public String getSessionId() {
            return sessionId;
        }

        public void setSessionId(String sessionId) {
            this.sessionId = sessionId;
        }

        public QrAuthStatus getStatus() {
            return status;
        }

        public void setStatus(QrAuthStatus status) {
            this.status = status;
        }

        public String getQrCodeUrl() {
            return qrCodeUrl;
        }

        public void setQrCodeUrl(String qrCodeUrl) {
            this.qrCodeUrl = qrCodeUrl;
        }

        public Instant getExpiresAt() {
            return expiresAt;
        }

        public void setExpiresAt(Instant expiresAt) {
            this.expiresAt = expiresAt;
        }
    }

    public static class TokenRequest {
        private String token;

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }
    }
}
