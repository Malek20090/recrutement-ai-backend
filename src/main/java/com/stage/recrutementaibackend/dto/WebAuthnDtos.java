package com.stage.recrutementaibackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.Map;

public final class WebAuthnDtos {

    private WebAuthnDtos() {
    }

    public static class OptionsRequest {
        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "L'email est invalide.")
        private String email;

        private String origin;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getOrigin() {
            return origin;
        }

        public void setOrigin(String origin) {
            this.origin = origin;
        }
    }

    public static class OptionsResponse {
        private String challenge;
        private String rpId;
        private String rpName;
        private String userId;
        private String userName;
        private long timeout;
        private List<String> allowedOrigins;

        public OptionsResponse(
                String challenge,
                String rpId,
                String rpName,
                String userId,
                String userName,
                long timeout,
                List<String> allowedOrigins
        ) {
            this.challenge = challenge;
            this.rpId = rpId;
            this.rpName = rpName;
            this.userId = userId;
            this.userName = userName;
            this.timeout = timeout;
            this.allowedOrigins = allowedOrigins;
        }

        public String getChallenge() {
            return challenge;
        }

        public String getRpId() {
            return rpId;
        }

        public String getRpName() {
            return rpName;
        }

        public String getUserId() {
            return userId;
        }

        public String getUserName() {
            return userName;
        }

        public long getTimeout() {
            return timeout;
        }

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }
    }

    public static class VerifyRequest {
        @NotBlank(message = "Le challenge est obligatoire.")
        private String challenge;

        @NotBlank(message = "L'origine est obligatoire.")
        private String origin;

        private Map<String, Object> credential;

        public String getChallenge() {
            return challenge;
        }

        public void setChallenge(String challenge) {
            this.challenge = challenge;
        }

        public String getOrigin() {
            return origin;
        }

        public void setOrigin(String origin) {
            this.origin = origin;
        }

        public Map<String, Object> getCredential() {
            return credential;
        }

        public void setCredential(Map<String, Object> credential) {
            this.credential = credential;
        }
    }
}
