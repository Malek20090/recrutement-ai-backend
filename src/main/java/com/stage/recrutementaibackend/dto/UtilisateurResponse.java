package com.stage.recrutementaibackend.dto;

import com.stage.recrutementaibackend.entity.Role;
import com.stage.recrutementaibackend.entity.Utilisateur;

public class UtilisateurResponse {

    private Long id;

    private String nom;

    private String prenom;

    private String email;

    private String telephone;

    private Role role;

    private boolean actif;

    public UtilisateurResponse() {
    }

    public UtilisateurResponse(Utilisateur utilisateur) {
        this.id = utilisateur.getId();
        this.nom = utilisateur.getNom();
        this.prenom = utilisateur.getPrenom();
        this.email = utilisateur.getEmail();
        this.telephone = utilisateur.getTelephone();
        this.role = utilisateur.getRole();
        this.actif = utilisateur.isActif();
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

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
