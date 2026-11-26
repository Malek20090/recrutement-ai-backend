package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Fonctionnalité ajoutée (refonte page détail offre candidat) : une alerte
 * emploi enregistrée par un candidat ("Recevez des offres similaires" /
 * "Activer les alertes"). Ne déclenche pour l'instant aucun envoi
 * automatique (pas d'infrastructure de notification programmée existante à
 * réutiliser) — seule la persistance de la préférence est implémentée, ce
 * qui reste honnête vis-à-vis de l'utilisateur plutôt que de simuler un
 * envoi qui n'existe pas.
 */
@Entity
@Table(name = "alertes_emploi")
public class AlerteEmploi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidat_id", nullable = false)
    private Long candidatId;

    @Column(name = "mot_cle")
    private String motCle;

    private String localisation;

    @Column(name = "type_contrat")
    private String typeContrat;

    private boolean teletravail;

    /** IMMEDIATE, QUOTIDIENNE ou HEBDOMADAIRE. */
    private String frequence = "QUOTIDIENNE";

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    public AlerteEmploi() {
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

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}
