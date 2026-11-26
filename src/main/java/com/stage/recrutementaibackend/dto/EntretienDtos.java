package com.stage.recrutementaibackend.dto;

import java.util.List;

public final class EntretienDtos {

    private EntretienDtos() {
    }

    public static class EntretienResponse {
        private Long id;
        private Long candidatureId;
        private Long candidatId;
        private String candidatNom;
        private String candidatEmail;
        private Long offreId;
        private String offreTitre;
        private String entreprise;
        private String typeContrat;
        private Long recruteurId;
        private String recruteurNom;
        private String dateEntretien;
        private String heureDebut;
        private String heureFin;
        private String type;
        private String lieuOuOutil;
        private String statut;
        private String notes;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getCandidatureId() {
            return candidatureId;
        }

        public void setCandidatureId(Long candidatureId) {
            this.candidatureId = candidatureId;
        }

        public Long getCandidatId() {
            return candidatId;
        }

        public void setCandidatId(Long candidatId) {
            this.candidatId = candidatId;
        }

        public String getCandidatNom() {
            return candidatNom;
        }

        public void setCandidatNom(String candidatNom) {
            this.candidatNom = candidatNom;
        }

        public String getCandidatEmail() {
            return candidatEmail;
        }

        public void setCandidatEmail(String candidatEmail) {
            this.candidatEmail = candidatEmail;
        }

        public Long getOffreId() {
            return offreId;
        }

        public void setOffreId(Long offreId) {
            this.offreId = offreId;
        }

        public String getOffreTitre() {
            return offreTitre;
        }

        public void setOffreTitre(String offreTitre) {
            this.offreTitre = offreTitre;
        }

        public String getEntreprise() {
            return entreprise;
        }

        public void setEntreprise(String entreprise) {
            this.entreprise = entreprise;
        }

        public String getTypeContrat() {
            return typeContrat;
        }

        public void setTypeContrat(String typeContrat) {
            this.typeContrat = typeContrat;
        }

        public Long getRecruteurId() {
            return recruteurId;
        }

        public void setRecruteurId(Long recruteurId) {
            this.recruteurId = recruteurId;
        }

        public String getRecruteurNom() {
            return recruteurNom;
        }

        public void setRecruteurNom(String recruteurNom) {
            this.recruteurNom = recruteurNom;
        }

        public String getDateEntretien() {
            return dateEntretien;
        }

        public void setDateEntretien(String dateEntretien) {
            this.dateEntretien = dateEntretien;
        }

        public String getHeureDebut() {
            return heureDebut;
        }

        public void setHeureDebut(String heureDebut) {
            this.heureDebut = heureDebut;
        }

        public String getHeureFin() {
            return heureFin;
        }

        public void setHeureFin(String heureFin) {
            this.heureFin = heureFin;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getLieuOuOutil() {
            return lieuOuOutil;
        }

        public void setLieuOuOutil(String lieuOuOutil) {
            this.lieuOuOutil = lieuOuOutil;
        }

        public String getStatut() {
            return statut;
        }

        public void setStatut(String statut) {
            this.statut = statut;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }

    public static class EntretienUpsertRequest {
        private Long candidatureId;
        private Long recruteurId;
        private String dateEntretien;
        private String heureDebut;
        private String heureFin;
        private String type;
        private String lieuOuOutil;
        private String statut;
        private String notes;

        public Long getCandidatureId() {
            return candidatureId;
        }

        public void setCandidatureId(Long candidatureId) {
            this.candidatureId = candidatureId;
        }

        public Long getRecruteurId() {
            return recruteurId;
        }

        public void setRecruteurId(Long recruteurId) {
            this.recruteurId = recruteurId;
        }

        public String getDateEntretien() {
            return dateEntretien;
        }

        public void setDateEntretien(String dateEntretien) {
            this.dateEntretien = dateEntretien;
        }

        public String getHeureDebut() {
            return heureDebut;
        }

        public void setHeureDebut(String heureDebut) {
            this.heureDebut = heureDebut;
        }

        public String getHeureFin() {
            return heureFin;
        }

        public void setHeureFin(String heureFin) {
            this.heureFin = heureFin;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getLieuOuOutil() {
            return lieuOuOutil;
        }

        public void setLieuOuOutil(String lieuOuOutil) {
            this.lieuOuOutil = lieuOuOutil;
        }

        public String getStatut() {
            return statut;
        }

        public void setStatut(String statut) {
            this.statut = statut;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }

    public static class EntretienStatsDto {
        private long total;
        private long entretiensAVenir;
        private long termines;
        private long annules;
        private double tauxParticipation;

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public long getEntretiensAVenir() {
            return entretiensAVenir;
        }

        public void setEntretiensAVenir(long entretiensAVenir) {
            this.entretiensAVenir = entretiensAVenir;
        }

        public long getTermines() {
            return termines;
        }

        public void setTermines(long termines) {
            this.termines = termines;
        }

        public long getAnnules() {
            return annules;
        }

        public void setAnnules(long annules) {
            this.annules = annules;
        }

        public double getTauxParticipation() {
            return tauxParticipation;
        }

        public void setTauxParticipation(double tauxParticipation) {
            this.tauxParticipation = tauxParticipation;
        }
    }

    public static class PageDto<T> {
        private List<T> content;
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;

        public PageDto() {
        }

        public PageDto(List<T> content, int page, int size, long totalElements, int totalPages) {
            this.content = content;
            this.page = page;
            this.size = size;
            this.totalElements = totalElements;
            this.totalPages = totalPages;
        }

        public List<T> getContent() {
            return content;
        }

        public void setContent(List<T> content) {
            this.content = content;
        }

        public int getPage() {
            return page;
        }

        public void setPage(int page) {
            this.page = page;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        public long getTotalElements() {
            return totalElements;
        }

        public void setTotalElements(long totalElements) {
            this.totalElements = totalElements;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }
    }
}
