package com.stage.recrutementaibackend.dto;

public final class DocumentCandidatDtos {

    private DocumentCandidatDtos() {
    }

    public static class DocumentResponse {
        private Long id;
        private String categorie;
        private String nomOriginal;
        private String url;
        private String typeMime;
        private long tailleOctets;
        private String dateAjout;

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

        public String getNomOriginal() {
            return nomOriginal;
        }

        public void setNomOriginal(String nomOriginal) {
            this.nomOriginal = nomOriginal;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getTypeMime() {
            return typeMime;
        }

        public void setTypeMime(String typeMime) {
            this.typeMime = typeMime;
        }

        public long getTailleOctets() {
            return tailleOctets;
        }

        public void setTailleOctets(long tailleOctets) {
            this.tailleOctets = tailleOctets;
        }

        public String getDateAjout() {
            return dateAjout;
        }

        public void setDateAjout(String dateAjout) {
            this.dateAjout = dateAjout;
        }
    }
}
