package com.stage.recrutementaibackend.dto;

import java.util.List;

public final class ManagerDecisionDtos {

    private ManagerDecisionDtos() {
    }

    public static class EntretienResumeDto {
        private Long id;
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

    public static class FileAttenteItemDto {
        private Long candidatureId;
        private String candidatNom;
        private String candidatEmail;
        private String offreTitre;
        private String dateCandidature;
        private Integer score;
        private List<EntretienResumeDto> entretiens;

        public Long getCandidatureId() {
            return candidatureId;
        }

        public void setCandidatureId(Long candidatureId) {
            this.candidatureId = candidatureId;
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

        public String getOffreTitre() {
            return offreTitre;
        }

        public void setOffreTitre(String offreTitre) {
            this.offreTitre = offreTitre;
        }

        public String getDateCandidature() {
            return dateCandidature;
        }

        public void setDateCandidature(String dateCandidature) {
            this.dateCandidature = dateCandidature;
        }

        public Integer getScore() {
            return score;
        }

        public void setScore(Integer score) {
            this.score = score;
        }

        public List<EntretienResumeDto> getEntretiens() {
            return entretiens;
        }

        public void setEntretiens(List<EntretienResumeDto> entretiens) {
            this.entretiens = entretiens;
        }
    }

    public static class DecisionRequest {
        private String statut;
        private String commentaire;

        public String getStatut() {
            return statut;
        }

        public void setStatut(String statut) {
            this.statut = statut;
        }

        public String getCommentaire() {
            return commentaire;
        }

        public void setCommentaire(String commentaire) {
            this.commentaire = commentaire;
        }
    }

    public static class DecisionHistoriqueDto {
        private Long candidatureId;
        private String candidatNom;
        private String offreTitre;
        private String statut;
        private String commentaireManager;
        private String dateDecision;

        public Long getCandidatureId() {
            return candidatureId;
        }

        public void setCandidatureId(Long candidatureId) {
            this.candidatureId = candidatureId;
        }

        public String getCandidatNom() {
            return candidatNom;
        }

        public void setCandidatNom(String candidatNom) {
            this.candidatNom = candidatNom;
        }

        public String getOffreTitre() {
            return offreTitre;
        }

        public void setOffreTitre(String offreTitre) {
            this.offreTitre = offreTitre;
        }

        public String getStatut() {
            return statut;
        }

        public void setStatut(String statut) {
            this.statut = statut;
        }

        public String getCommentaireManager() {
            return commentaireManager;
        }

        public void setCommentaireManager(String commentaireManager) {
            this.commentaireManager = commentaireManager;
        }

        public String getDateDecision() {
            return dateDecision;
        }

        public void setDateDecision(String dateDecision) {
            this.dateDecision = dateDecision;
        }
    }
}
