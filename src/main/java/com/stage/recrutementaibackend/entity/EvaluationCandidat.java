package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Évaluation formelle d'un candidat par un recruteur, sur 5 critères notés de
 * 1 à 5 (Admin/Recruteur > Fiche candidat > Évaluations). Toujours saisie
 * manuellement — jamais une note générée ou déduite automatiquement.
 */
@Entity
@Table(name = "evaluations_candidat")
public class EvaluationCandidat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidat_id", nullable = false)
    private Long candidatId;

    @Column(name = "evaluateur_id")
    private Long evaluateurId;

    @Column(name = "evaluateur_nom")
    private String evaluateurNom;

    @Column(name = "competences_techniques", nullable = false)
    private Integer competencesTechniques;

    @Column(nullable = false)
    private Integer communication;

    @Column(nullable = false)
    private Integer experience;

    @Column(nullable = false)
    private Integer motivation;

    @Column(name = "adequation_poste", nullable = false)
    private Integer adequationPoste;

    @Column(length = 2000)
    private String commentaire;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    public EvaluationCandidat() {
    }

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
    }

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

    public Long getEvaluateurId() {
        return evaluateurId;
    }

    public void setEvaluateurId(Long evaluateurId) {
        this.evaluateurId = evaluateurId;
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
