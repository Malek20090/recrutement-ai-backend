package com.stage.recrutementaibackend.dto;

public final class AlerteEmploiDtos {

    private AlerteEmploiDtos() {
    }

    public static class AlerteEmploiRequest {
        private String motCle;
        private String localisation;
        private String typeContrat;
        private boolean teletravail;
        private String frequence;

        public String getMotCle() {
            return motCle;
        }

        public void setMotCle(String motCle) {
            this.motCle = motCle;
        }

        public String getLocalisation() {
            return localisation;
        }

        public void setLocalisation(String localisation) {
            this.localisation = localisation;
        }

        public String getTypeContrat() {
            return typeContrat;
        }

        public void setTypeContrat(String typeContrat) {
            this.typeContrat = typeContrat;
        }

        public boolean isTeletravail() {
            return teletravail;
        }

        public void setTeletravail(boolean teletravail) {
            this.teletravail = teletravail;
        }

        public String getFrequence() {
            return frequence;
        }

        public void setFrequence(String frequence) {
            this.frequence = frequence;
        }
    }

    public static class AlerteEmploiResponse {
        private Long id;
        private String motCle;
        private String localisation;
        private String typeContrat;
        private boolean teletravail;
        private String frequence;
        private String dateCreation;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getMotCle() {
            return motCle;
        }

        public void setMotCle(String motCle) {
            this.motCle = motCle;
        }

        public String getLocalisation() {
            return localisation;
        }

        public void setLocalisation(String localisation) {
            this.localisation = localisation;
        }

        public String getTypeContrat() {
            return typeContrat;
        }

        public void setTypeContrat(String typeContrat) {
            this.typeContrat = typeContrat;
        }

        public boolean isTeletravail() {
            return teletravail;
        }

        public void setTeletravail(boolean teletravail) {
            this.teletravail = teletravail;
        }

        public String getFrequence() {
            return frequence;
        }

        public void setFrequence(String frequence) {
            this.frequence = frequence;
        }

        public String getDateCreation() {
            return dateCreation;
        }

        public void setDateCreation(String dateCreation) {
            this.dateCreation = dateCreation;
        }
    }
}
