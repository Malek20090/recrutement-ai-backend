package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Clé API développeur (Admin > Paramètres > Intégrations). La clé en clair
 * n'est jamais persistée : seule son empreinte SHA-256 (hash) l'est, pour
 * une recherche directe lors de l'authentification par clé
 * (voir ApiKeyAuthenticationFilter). Le préfixe est un fragment court et
 * non sensible, affiché à l'utilisateur pour qu'il identifie sa clé dans la
 * liste sans jamais revoir le secret complet après sa création.
 */
@Entity
@Table(name = "cles_api")
public class CleApi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_id", nullable = false)
    private Long utilisateurId;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 20)
    private String prefixe;

    @Column(nullable = false, length = 64, unique = true)
    private String hash;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_derniere_utilisation")
    private LocalDateTime dateDerniereUtilisation;

    private boolean actif = true;

    public CleApi() {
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

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrefixe() {
        return prefixe;
    }

    public void setPrefixe(String prefixe) {
        this.prefixe = prefixe;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateDerniereUtilisation() {
        return dateDerniereUtilisation;
    }

    public void setDateDerniereUtilisation(LocalDateTime dateDerniereUtilisation) {
        this.dateDerniereUtilisation = dateDerniereUtilisation;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
