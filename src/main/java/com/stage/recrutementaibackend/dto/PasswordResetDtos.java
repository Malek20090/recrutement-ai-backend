package com.stage.recrutementaibackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTOs pour le flux "mot de passe oublié" (voir PasswordResetService).
 *
 * Comme pour l'inscription, la demande de réinitialisation ne révèle jamais
 * si l'email existe ou non côté serveur : la réponse est toujours la même,
 * qu'un compte corresponde ou pas, pour ne pas permettre de découvrir quels
 * emails sont inscrits sur la plateforme.
 */
public final class PasswordResetDtos {

    private PasswordResetDtos() {
    }

    public static class DemanderReinitialisationRequest {
        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "L'email est invalide.")
        private String email;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    public static class ReinitialiserMotDePasseRequest {
        @NotBlank(message = "Le jeton de reinitialisation est obligatoire.")
        private String token;

        @NotBlank(message = "Le nouveau mot de passe est requis.")
        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caracteres.")
        private String nouveauMotDePasse;

        @NotBlank(message = "La confirmation du mot de passe est requise.")
        private String confirmationMotDePasse;

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getNouveauMotDePasse() {
            return nouveauMotDePasse;
        }

        public void setNouveauMotDePasse(String nouveauMotDePasse) {
            this.nouveauMotDePasse = nouveauMotDePasse;
        }

        public String getConfirmationMotDePasse() {
            return confirmationMotDePasse;
        }

        public void setConfirmationMotDePasse(String confirmationMotDePasse) {
            this.confirmationMotDePasse = confirmationMotDePasse;
        }
    }
}
