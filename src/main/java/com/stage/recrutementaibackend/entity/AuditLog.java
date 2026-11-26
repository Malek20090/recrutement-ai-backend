package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Journal d'audit des actions sensibles réalisées par les utilisateurs
 * (modification de statut de candidature, création/modification/suppression
 * d'entretien...). Sert au classement des recruteurs (activité réelle) et à
 * la détection d'anomalies (volume d'actions inhabituel, suppressions en
 * série, actions à des heures inhabituelles).
 */
@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_id")
    private Long utilisateurId;

    @Column(nullable = false)
    private String action;

    private String entite;

    @Column(name = "entite_id")
    private Long entiteId;

    private String details;

    @Column(name = "date_action", nullable = false)
    private LocalDateTime dateAction;

    public AuditLog() {
    }

    @PrePersist
    public void prePersist() {
        if (dateAction == null) {
            dateAction = LocalDateTime.now();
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

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntite() {
        return entite;
    }

    public void setEntite(String entite) {
        this.entite = entite;
    }

    public Long getEntiteId() {
        return entiteId;
    }

    public void setEntiteId(Long entiteId) {
        this.entiteId = entiteId;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public LocalDateTime getDateAction() {
        return dateAction;
    }

    public void setDateAction(LocalDateTime dateAction) {
        this.dateAction = dateAction;
    }
}
