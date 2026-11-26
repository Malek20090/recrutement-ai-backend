package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Fonctionnalité ajoutée : "Signaler un problème" côté candidat. Persiste
 * réellement le signalement en base pour un examen ultérieur — aucune
 * notification automatique à une équipe support n'existe dans ce projet,
 * donc on ne prétend pas en déclencher une (même approche honnête que
 * AlerteEmploi).
 */
@Entity
@Table(name = "signalements_probleme")
public class SignalementProbleme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_id", nullable = false)
    private Long utilisateurId;

    /** BUG, CONTENU_INAPPROPRIE, PROBLEME_TECHNIQUE, SUGGESTION ou AUTRE. */
    @Column(nullable = false, length = 40)
    private String categorie = "AUTRE";

    @Column(nullable = false, length = 150)
    private String sujet;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "page_concernee")
    private String pageConcernee;

    /** NOUVEAU, EN_COURS ou RESOLU. */
    @Column(nullable = false, length = 20)
    private String statut = "NOUVEAU";

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    public SignalementProbleme() {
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

    public Long getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Long utilisateurId) {
        this.utilisateurId = utilisateurId;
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

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}
