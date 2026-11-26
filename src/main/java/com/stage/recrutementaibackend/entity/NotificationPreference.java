package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Préférences de notification d'un utilisateur (PHASE 4). Une catégorie
 * désactivée n'empêche pas de consulter les notifications déjà reçues :
 * elle bloque uniquement la création de nouvelles notifications de ce type
 * (voir NotificationService#creerSiAbsent).
 * <p>
 * Une seule ligne par utilisateur (utilisateurId unique). Son absence
 * signifie "toutes les catégories activées" — le comportement historique de
 * l'application avant l'introduction de cette fonctionnalité — donc aucune
 * ligne n'est créée tant que l'utilisateur n'a pas modifié ses préférences
 * au moins une fois (voir NotificationService#obtenirPreferences).
 */
@Entity
@Table(name = "notification_preferences")
public class NotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_id", nullable = false, unique = true)
    private Long utilisateurId;

    @Column(name = "notif_candidature", nullable = false)
    private boolean candidature = true;

    @Column(name = "notif_candidat", nullable = false)
    private boolean candidat = true;

    @Column(name = "notif_entretien", nullable = false)
    private boolean entretien = true;

    @Column(name = "notif_offre", nullable = false)
    private boolean offre = true;

    @Column(name = "notif_ia", nullable = false)
    private boolean ia = true;

    @Column(name = "notif_systeme", nullable = false)
    private boolean systeme = true;

    @Column(name = "notif_alerte", nullable = false)
    private boolean alerte = true;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    public NotificationPreference() {
    }

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
    }

    @PreUpdate
    public void preUpdate() {
        dateModification = LocalDateTime.now();
    }

    /** Indique si les notifications du type donné sont activées pour cet utilisateur. */
    public boolean estActive(NotificationType type) {
        if (type == null) {
            return true;
        }
        return switch (type) {
            case CANDIDATURE -> candidature;
            case CANDIDAT -> candidat;
            case ENTRETIEN -> entretien;
            case OFFRE -> offre;
            case IA -> ia;
            case SYSTEME -> systeme;
            case ALERTE -> alerte;
        };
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

    public boolean isCandidature() {
        return candidature;
    }

    public void setCandidature(boolean candidature) {
        this.candidature = candidature;
    }

    public boolean isCandidat() {
        return candidat;
    }

    public void setCandidat(boolean candidat) {
        this.candidat = candidat;
    }

    public boolean isEntretien() {
        return entretien;
    }

    public void setEntretien(boolean entretien) {
        this.entretien = entretien;
    }

    public boolean isOffre() {
        return offre;
    }

    public void setOffre(boolean offre) {
        this.offre = offre;
    }

    public boolean isIa() {
        return ia;
    }

    public void setIa(boolean ia) {
        this.ia = ia;
    }

    public boolean isSysteme() {
        return systeme;
    }

    public void setSysteme(boolean systeme) {
        this.systeme = systeme;
    }

    public boolean isAlerte() {
        return alerte;
    }

    public void setAlerte(boolean alerte) {
        this.alerte = alerte;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }
}
