package com.stage.recrutementaibackend.dto;

import com.stage.recrutementaibackend.dto.CvDtos.CompetenceCvDto;
import com.stage.recrutementaibackend.dto.CvDtos.ExperienceDto;
import com.stage.recrutementaibackend.dto.CvDtos.FormationDto;

import java.time.LocalDateTime;
import java.util.List;

public final class CandidatDtos {

    private CandidatDtos() {
    }

    /**
     * Fiche candidat agrégée pour /recruteur/candidats/:id — combine
     * l'entité Candidat, le CV structuré du candidat (CvProfil, quand un
     * compte utilisateur est rattaché) et des compteurs dérivés
     * (candidatures/entretiens). Aucun champ n'est inventé : un champ sans
     * donnée réelle reste null et doit être affiché comme "—" côté frontend.
     */
    public static class CandidatDetailResponse {
        private Long id;
        private String nom;
        private String prenom;
        private String email;
        private String telephone;
        private String statut;
        private String source;
        private String localisation;
        private String titreProfessionnel;
        private LocalDateTime dateInscription;
        private List<CompetenceCvDto> competences;
        private List<ExperienceDto> experiences;
        private List<FormationDto> formations;
        private int nombreCandidatures;
        private int nombreEntretiens;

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

        public String getPrenom() {
            return prenom;
        }

        public void setPrenom(String prenom) {
            this.prenom = prenom;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getTelephone() {
            return telephone;
        }

        public void setTelephone(String telephone) {
            this.telephone = telephone;
        }

        public String getStatut() {
            return statut;
        }

        public void setStatut(String statut) {
            this.statut = statut;
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }

        public String getLocalisation() {
            return localisation;
        }

        public void setLocalisation(String localisation) {
            this.localisation = localisation;
        }

        public String getTitreProfessionnel() {
            return titreProfessionnel;
        }

        public void setTitreProfessionnel(String titreProfessionnel) {
            this.titreProfessionnel = titreProfessionnel;
        }

        public LocalDateTime getDateInscription() {
            return dateInscription;
        }

        public void setDateInscription(LocalDateTime dateInscription) {
            this.dateInscription = dateInscription;
        }

        public List<CompetenceCvDto> getCompetences() {
            return competences;
        }

        public void setCompetences(List<CompetenceCvDto> competences) {
            this.competences = competences;
        }

        public List<ExperienceDto> getExperiences() {
            return experiences;
        }

        public void setExperiences(List<ExperienceDto> experiences) {
            this.experiences = experiences;
        }

        public List<FormationDto> getFormations() {
            return formations;
        }

        public void setFormations(List<FormationDto> formations) {
            this.formations = formations;
        }

        public int getNombreCandidatures() {
            return nombreCandidatures;
        }

        public void setNombreCandidatures(int nombreCandidatures) {
            this.nombreCandidatures = nombreCandidatures;
        }

        public int getNombreEntretiens() {
            return nombreEntretiens;
        }

        public void setNombreEntretiens(int nombreEntretiens) {
            this.nombreEntretiens = nombreEntretiens;
        }
    }

    /** Un événement de l'historique du candidat (GET /api/candidats/{id}/historique). */
    public static class HistoriqueEvenement {
        private LocalDateTime date;
        private String action;
        private String details;

        public LocalDateTime getDate() {
            return date;
        }

        public void setDate(LocalDateTime date) {
            this.date = date;
        }

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public String getDetails() {
            return details;
        }

        public void setDetails(String details) {
            this.details = details;
        }
    }
}
