package com.stage.recrutementaibackend.dto;

public final class SignalementProblemeDtos {

    private SignalementProblemeDtos() {
    }

    public static class SignalementProblemeRequest {
        private String categorie;
        private String sujet;
        private String description;
        private String pageConcernee;

        public String getCategorie() {
            return categorie;
        }

        public void setCategorie(String categorie) {
            this.categorie = categorie;
        }

        public String getSujet() {
            return sujet;
        }

        public void setSujet(String sujet) {
            this.sujet = sujet;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getPageConcernee() {
            return pageConcernee;
        }

        public void setPageConcernee(String pageConcernee) {
            this.pageConcernee = pageConcernee;
        }
    }

    public static class SignalementProblemeResponse {
        private Long id;
        private String categorie;
        private String sujet;
        private String description;
        private String pageConcernee;
        private String statut;
        private String dateCreation;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getCategorie() {
            return categorie;
        }

        public void setCategorie(String categorie) {
            this.categorie = categorie;
        }

        public String getSujet() {
            return sujet;
        }

        public void setSujet(String sujet) {
            this.sujet = sujet;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getPageConcernee() {
            return pageConcernee;
        }

        public void setPageConcernee(String pageConcernee) {
            this.pageConcernee = pageConcernee;
        }

        public String getStatut() {
            return statut;
        }

        public void setStatut(String statut) {
            this.statut = statut;
        }

        public String getDateCreation() {
            return dateCreation;
        }

        public void setDateCreation(String dateCreation) {
            this.dateCreation = dateCreation;
        }
    }
}
