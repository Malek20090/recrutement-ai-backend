package com.stage.recrutementaibackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public final class WebAuthnDtos {

    private WebAuthnDtos() {
    }

    public static class OptionsRequest {
        /**
         * Sert a retrouver le compte (REGISTER : compte deja cree via le
         * formulaire d'inscription ; AUTHENTICATE : recherche des
         * credentials deja enregistrees pour construire allowCredentials).
         */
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

    /**
     * Le corps de la reponse WebAuthn du navigateur est transmis tel quel
     * (format JSON standard PublicKeyCredential.toJSON()) sous forme de Map,
     * puis re-serialise pour etre passe a webauthn4j
     * (parseRegistrationResponseJSON / parseAuthenticationResponseJSON).
     */
    public static class VerifyRequest {
        @NotBlank(message = "Le challenge est obligatoire.")
        private String challenge;

        @NotBlank(message = "L'origine est obligatoire.")
        private String origin;

        @NotNull(message = "La credential est obligatoire.")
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
