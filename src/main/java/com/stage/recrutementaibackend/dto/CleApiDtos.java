package com.stage.recrutementaibackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * DTOs pour l'onglet Admin > Paramètres > Intégrations > Clés API.
 *
 * Seul CleApiCreeeResponse porte la clé en clair (cleEnClair) : elle n'est
 * renvoyée qu'une seule fois, à l'instant de la création, jamais stockée ni
 * ré-exposée ensuite (voir CleApi.hash côté entité).
 */
public final class CleApiDtos {

    private CleApiDtos() {
    }

    public static class CreerCleApiRequest {
        @NotBlank(message = "Le nom de la clé est requis.")
        @Size(max = 100, message = "Le nom ne doit pas depasser 100 caracteres.")
        private String nom;

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }
    }

    public static class CleApiResponse {
        private Long id;
        private String nom;
        private String prefixe;
        private LocalDateTime dateCreation;
        private LocalDateTime dateDerniereUtilisation;
        private boolean actif;

        public CleApiResponse() {
        }

        public CleApiResponse(
                Long id,
                String nom,
                String prefixe,
                LocalDateTime dateCreation,
                LocalDateTime dateDerniereUtilisation,
                boolean actif
        ) {
            this.id = id;
            this.nom = nom;
            this.prefixe = prefixe;
            this.dateCreation = dateCreation;
            this.dateDerniereUtilisation = dateDerniereUtilisation;
            this.actif = actif;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getPrefixe() {
            return prefixe;
        }

        public void setPrefixe(String prefixe) {
            this.prefixe = prefixe;
        }

        public LocalDateTime getDateCreation() {
            return dateCreation;
        }

        public void setDateCreation(LocalDateTime dateCreation) {
            this.dateCreation = dateCreation;
        }

        public LocalDateTime getDateDerniereUtilisation() {
            return dateDerniereUtilisation;
        }

        public void setDateDerniereUtilisation(LocalDateTime dateDerniereUtilisation) {
            this.dateDerniereUtilisation = dateDerniereUtilisation;
        }

        public boolean isActif() {
            return actif;
        }

        public void setActif(boolean actif) {
            this.actif = actif;
        }
    }

    public static class CleApiCreeeResponse {
        private CleApiResponse cle;
        private String cleEnClair;

        public CleApiCreeeResponse() {
        }

        public CleApiCreeeResponse(CleApiResponse cle, String cleEnClair) {
            this.cle = cle;
            this.cleEnClair = cleEnClair;
        }

        public CleApiResponse getCle() {
            return cle;
        }

        public void setCle(CleApiResponse cle) {
            this.cle = cle;
        }

        public String getCleEnClair() {
            return cleEnClair;
        }

        public void setCleEnClair(String cleEnClair) {
            this.cleEnClair = cleEnClair;
        }
    }
}
