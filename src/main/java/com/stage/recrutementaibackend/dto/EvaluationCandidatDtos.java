package com.stage.recrutementaibackend.dto;

import java.time.LocalDateTime;

public final class EvaluationCandidatDtos {

    private EvaluationCandidatDtos() {
    }

    public static class EvaluationResponse {
        private Long id;
        private Long candidatId;
        private String evaluateurNom;
        private Integer competencesTechniques;
        private Integer communication;
        private Integer experience;
        private Integer motivation;
        private Integer adequationPoste;
        private double moyenne;
        private String commentaire;
        private LocalDateTime dateCreation;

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

        public String getEvaluateurNom() {
            return evaluateurNom;
        }

        public void setEvaluateurNom(String evaluateurNom) {
            this.evaluateurNom = evaluateurNom;
        }

        public Integer getCompetencesTechniques() {
            return competencesTechniques;
        }

        public void setCompetencesTechniques(Integer competencesTechniques) {
            this.competencesTechniques = competencesTechniques;
        }

        public Integer getCommunication() {
            return communication;
        }

        public void setCommunication(Integer communication) {
            this.communication = communication;
        }

        public Integer getExperience() {
            return experience;
        }

        public void setExperience(Integer experience) {
            this.experience = experience;
        }

        public Integer getMotivation() {
            return motivation;
        }

        public void setMotivation(Integer motivation) {
            this.motivation = motivation;
        }

        public Integer getAdequationPoste() {
            return adequationPoste;
        }

        public void setAdequationPoste(Integer adequationPoste) {
            this.adequationPoste = adequationPoste;
        }

        public double getMoyenne() {
            return moyenne;
        }

        public void setMoyenne(double moyenne) {
            this.moyenne = moyenne;
        }

        public String getCommentaire() {
            return commentaire;
        }

        public void setCommentaire(String commentaire) {
            this.commentaire = commentaire;
        }

        public LocalDateTime getDateCreation() {
            return dateCreation;
        }

        public void setDateCreation(LocalDateTime dateCreation) {
            this.dateCreation = dateCreation;
        }
    }

    public static class EvaluationRequest {
        private Integer competencesTechniques;
        private Integer communication;
        private Integer experience;
        private Integer motivation;
        private Integer adequationPoste;
        private String commentaire;

        public Integer getCompetencesTechniques() {
            return competencesTechniques;
        }

        public void setCompetencesTechniques(Integer competencesTechniques) {
            this.competencesTechniques = competencesTechniques;
        }

        public Integer getCommunication() {
            return communication;
        }

        public void setCommunication(Integer communication) {
            this.communication = communication;
        }

        public Integer getExperience() {
            return experience;
        }

        public void setExperience(Integer experience) {
            this.experience = experience;
        }

        public Integer getMotivation() {
            return motivation;
        }

        public void setMotivation(Integer motivation) {
            this.motivation = motivation;
        }

        public Integer getAdequationPoste() {
            return adequationPoste;
        }

        public void setAdequationPoste(Integer adequationPoste) {
            this.adequationPoste = adequationPoste;
        }

        public String getCommentaire() {
            return commentaire;
        }

        public void setCommentaire(String commentaire) {
            this.commentaire = commentaire;
        }
    }
}
