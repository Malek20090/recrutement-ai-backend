package com.stage.recrutementaibackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "candidatures")
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "candidat_id")
    private Candidat candidat;

    @ManyToOne
    @JoinColumn(name = "offre_id")
    private Offre offre;

    private String dateCandidature;

    private String statut;

    @Column(length = 2000)
    private String message;

    /**
     * Fonctionnalité ajoutée : identifiant du recruteur qui a traité (modifié
     * le statut de) cette candidature. Colonne additive, nullable, jamais
     * rétro-remplie pour les lignes existantes — alimentée uniquement à
     * partir de maintenant par CandidatureService#modifierStatut, à partir de
     * l'utilisateur authentifié. Sert de signal honnête d'activité pour le
     * classement des recruteurs.
     */
    @Column(name = "traite_par_id")
    private Long traiteParId;

    /**
     * Fonctionnalité ajoutée : "Décisions manager". Commentaire/justification
     * interne du manager accompagnant sa décision (Accepté/Refusé) sur une
     * candidature en entretien — @JsonIgnore car c'est une note interne à
     * l'équipe de recrutement, jamais exposée au candidat via les endpoints
     * qui renvoient directement l'entité Candidature (ex : /api/candidatures/moi).
     * Exposée uniquement via les DTOs dédiés de ManagerDecisionService.
     */
    @JsonIgnore
    @Column(name = "commentaire_manager", length = 1000)
    private String commentaireManager;

    @JsonIgnore
    @Column(name = "date_decision_manager")
    private LocalDateTime dateDecisionManager;

    public Candidature() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Candidat getCandidat() {
        return candidat;
    }

    public void setCandidat(Candidat candidat) {
        this.candidat = candidat;
    }

    public Offre getOffre() {
        return offre;
    }

    public void setOffre(Offre offre) {
        this.offre = offre;
    }

    public String getDateCandidature() {
        return dateCandidature;
    }

    public void setDateCandidature(String dateCandidature) {
        this.dateCandidature = dateCandidature;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getTraiteParId() {
        return traiteParId;
    }

    public void setTraiteParId(Long traiteParId) {
        this.traiteParId = traiteParId;
    }

    public String getCommentaireManager() {
        return commentaireManager;
    }

    public void setCommentaireManager(String commentaireManager) {
        this.commentaireManager = commentaireManager;
    }

    public LocalDateTime getDateDecisionManager() {
        return dateDecisionManager;
    }

    public void setDateDecisionManager(LocalDateTime dateDecisionManager) {
        this.dateDecisionManager = dateDecisionManager;
    }
}
