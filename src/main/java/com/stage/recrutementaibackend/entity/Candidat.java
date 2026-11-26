package com.stage.recrutementaibackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "candidats")
public class Candidat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    private String email;
    private String telephone;

    /**
     * Fonctionnalité ajoutée (fiche candidat recruteur) : statut de
     * disponibilité du candidat, distinct du statut d'une candidature
     * précise. Colonne additive avec valeur par défaut — jamais laissée
     * "inconnue" pour un candidat existant, voir V19__candidat_statut_source.
     */
    private String statut = "DISPONIBLE";

    /**
     * Fonctionnalité ajoutée : d'où provient ce candidat (LinkedIn, site
     * carrière, recommandation...). Saisi manuellement par le recruteur,
     * jamais déduit — reste null tant qu'il n'a pas été renseigné.
     */
    private String source;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "utilisateur_id", unique = true)
    @JsonIgnore
    private Utilisateur utilisateur;

    public Candidat() {
    }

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

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public Long getUtilisateurId() {
        return utilisateur != null ? utilisateur.getId() : null;
    }
}
