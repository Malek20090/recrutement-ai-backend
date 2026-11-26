package com.stage.recrutementaibackend.dto;

import java.time.LocalDateTime;

public final class NoteCandidatDtos {

    private NoteCandidatDtos() {
    }

    public static class NoteResponse {
        private Long id;
        private Long candidatId;
        private String auteurNom;
        private String contenu;
        private LocalDateTime dateCreation;
        private LocalDateTime dateModification;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getCandidatId() {
            return candidatId;
        }

        public void setCandidatId(Long candidatId) {
            this.candidatId = candidatId;
        }

        public String getAuteurNom() {
            return auteurNom;
        }

        public void setAuteurNom(String auteurNom) {
            this.auteurNom = auteurNom;
        }

        public String getContenu() {
            return contenu;
        }

        public void setContenu(String contenu) {
            this.contenu = contenu;
        }

        public LocalDateTime getDateCreation() {
            return dateCreation;
        }

        public void setDateCreation(LocalDateTime dateCreation) {
            this.dateCreation = dateCreation;
        }

        public LocalDateTime getDateModification() {
            return dateModification;
        }

        public void setDateModification(LocalDateTime dateModification) {
            this.dateModification = dateModification;
        }
    }

    public static class NoteRequest {
        private String contenu;

        public String getContenu() {
            return contenu;
        }

        public void setContenu(String contenu) {
            this.contenu = contenu;
        }
    }
}
