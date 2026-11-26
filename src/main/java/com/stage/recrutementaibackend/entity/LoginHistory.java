package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Trace chaque tentative de connexion (succès ou échec). Sert de base à la
 * détection d'activité inhabituelle : nouvel appareil, échecs répétés,
 * connexions à des heures inhabituelles.
 *
 * Aucune IP en clair n'est conservée : seul un hash (SHA-256 + sel serveur)
 * est stocké, et aucune géolocalisation n'est effectuée.
 */
@Entity
@Table(name = "login_history")
public class LoginHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_id")
    private Long utilisateurId;

    @Column(name = "email_tentative")
    private String emailTentative;

    private boolean succes;

    @Column(name = "motif_echec")
    private String motifEchec;

    @Column(name = "ip_hash")
    private String ipHash;

    private String appareil;

    @Column(name = "date_connexion", nullable = false)
    private LocalDateTime dateConnexion;

    public LoginHistory() {
    }

    @PrePersist
    public void prePersist() {
        if (dateConnexion == null) {
            dateConnexion = LocalDateTime.now();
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

    public String getEmailTentative() {
        return emailTentative;
    }

    public void setEmailTentative(String emailTentative) {
        this.emailTentative = emailTentative;
    }

    public boolean isSucces() {
        return succes;
    }

    public void setSucces(boolean succes) {
        this.succes = succes;
    }

    public String getMotifEchec() {
        return motifEchec;
    }

    public void setMotifEchec(String motifEchec) {
        this.motifEchec = motifEchec;
    }

    public String getIpHash() {
        return ipHash;
    }

    public void setIpHash(String ipHash) {
        this.ipHash = ipHash;
    }

    public String getAppareil() {
        return appareil;
    }

    public void setAppareil(String appareil) {
        this.appareil = appareil;
    }

    public LocalDateTime getDateConnexion() {
        return dateConnexion;
    }

    public void setDateConnexion(LocalDateTime dateConnexion) {
        this.dateConnexion = dateConnexion;
    }
}
