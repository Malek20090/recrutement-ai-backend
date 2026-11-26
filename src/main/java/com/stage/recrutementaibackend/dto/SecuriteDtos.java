package com.stage.recrutementaibackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * DTOs pour l'onglet Admin > Paramètres > Sécurité.
 *
 * Périmètre volontairement restreint à ce qui est réellement supporté par le
 * backend : changement de mot de passe (avec vérification de l'ancien) et
 * historique de connexion self-service (table login_history existante).
 * Aucune donnée sur la double authentification ou les sessions actives
 * n'est exposée ici : ces fonctionnalités n'existent pas côté serveur et ne
 * doivent jamais être simulées côté client.
 */
public final class SecuriteDtos {

    private SecuriteDtos() {
    }

    public static class ChangerMotDePasseRequest {
        @NotBlank(message = "Le mot de passe actuel est requis.")
        private String motDePasseActuel;

        @NotBlank(message = "Le nouveau mot de passe est requis.")
        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caracteres.")
        private String nouveauMotDePasse;

        public String getMotDePasseActuel() {
            return motDePasseActuel;
        }

        public void setMotDePasseActuel(String motDePasseActuel) {
            this.motDePasseActuel = motDePasseActuel;
        }

        public String getNouveauMotDePasse() {
            return nouveauMotDePasse;
        }

        public void setNouveauMotDePasse(String nouveauMotDePasse) {
            this.nouveauMotDePasse = nouveauMotDePasse;
        }
    }

    /**
     * Etat de sécurité du compte. Les champs deuxFacteursActif et
     * sessionsActivesDisponibles sont volontairement des constantes (false /
     * false) : ils documentent explicitement qu'aucune de ces fonctions
     * n'est disponible, plutôt que d'omettre le champ (ce qui laisserait le
     * front deviner ou inventer un état).
     */
    public static class CompteSecuriteResponse {
        private LocalDateTime derniereModificationMotDePasse;
        private final boolean deuxFacteursDisponible = false;
        private final boolean sessionsActivesDisponible = false;

        public CompteSecuriteResponse() {
        }

        public CompteSecuriteResponse(LocalDateTime derniereModificationMotDePasse) {
            this.derniereModificationMotDePasse = derniereModificationMotDePasse;
        }

        public LocalDateTime getDerniereModificationMotDePasse() {
            return derniereModificationMotDePasse;
        }

        public void setDerniereModificationMotDePasse(LocalDateTime derniereModificationMotDePasse) {
            this.derniereModificationMotDePasse = derniereModificationMotDePasse;
        }

        public boolean isDeuxFacteursDisponible() {
            return deuxFacteursDisponible;
        }

        public boolean isSessionsActivesDisponible() {
            return sessionsActivesDisponible;
        }
    }

    public static class EvenementConnexionResponse {
        private LocalDateTime date;
        private boolean succes;
        private String motifEchec;
        private String appareil;

        public EvenementConnexionResponse() {
        }

        public EvenementConnexionResponse(LocalDateTime date, boolean succes, String motifEchec, String appareil) {
            this.date = date;
            this.succes = succes;
            this.motifEchec = motifEchec;
            this.appareil = appareil;
        }

        public LocalDateTime getDate() {
            return date;
        }

        public void setDate(LocalDateTime date) {
            this.date = date;
        }

        public boolean isSucces() {
            return succes;
        }

        public void setSucces(boolean succes) {
            this.succes = succes;
        }

        public String getMotifEchec() {
            return motifEchec;
        }

        public void setMotifEchec(String motifEchec) {
            this.motifEchec = motifEchec;
        }

        public String getAppareil() {
            return appareil;
        }

        public void setAppareil(String appareil) {
            this.appareil = appareil;
        }
    }
}
