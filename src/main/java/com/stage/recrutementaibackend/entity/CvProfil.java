package com.stage.recrutementaibackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "cv_profils")
public class CvProfil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "utilisateur_id", unique = true)
    @JsonIgnore
    private Utilisateur utilisateur;

    private String titreProfessionnel;

    private String localisation;

    private LocalDate dateNaissance;

    private String linkedin;

    private String github;

    @Column(columnDefinition = "TEXT")
    private String aPropos;

    @Column(columnDefinition = "LONGTEXT")
    private String photoDataUrl;

    @Column(columnDefinition = "LONGTEXT")
    private String experiencesJson;

    @Column(columnDefinition = "LONGTEXT")
    private String formationsJson;

    @Column(columnDefinition = "LONGTEXT")
    private String competencesJson;

    @Column(columnDefinition = "LONGTEXT")
    private String competencesHumainesJson;

    @Column(columnDefinition = "LONGTEXT")
    private String projetsJson;

    @Column(columnDefinition = "LONGTEXT")
    private String languesJson;

    @Column(columnDefinition = "LONGTEXT")
    private String interetsJson;

    @Column(columnDefinition = "LONGTEXT")
    private String certificationsJson;

    private String permisConduire;

    private String disponibilite;

    public String getInteretsJson() {
        return interetsJson;
    }

    public void setInteretsJson(String interetsJson) {
        this.interetsJson = interetsJson;
    }

    public String getPermisConduire() {
        return permisConduire;
    }

    public void setPermisConduire(String permisConduire) {
        this.permisConduire = permisConduire;
    }

    public String getDisponibilite() {
        return disponibilite;
    }

    public void setDisponibilite(String disponibilite) {
        this.disponibilite = disponibilite;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public String getTitreProfessionnel() {
        return titreProfessionnel;
    }

    public void setTitreProfessionnel(String titreProfessionnel) {
        this.titreProfessionnel = titreProfessionnel;
    }

    public String getLocalisation() {
        return localisation;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getLinkedin() {
        return linkedin;
    }

    public void setLinkedin(String linkedin) {
        this.linkedin = linkedin;
    }

    public String getGithub() {
        return github;
    }

    public void setGithub(String github) {
        this.github = github;
    }

    @JsonProperty("aPropos")
    public String getaPropos() {
        return aPropos;
    }

    @JsonProperty("aPropos")
    public void setaPropos(String aPropos) {
        this.aPropos = aPropos;
    }

    public String getPhotoDataUrl() {
        return photoDataUrl;
    }

    public void setPhotoDataUrl(String photoDataUrl) {
        this.photoDataUrl = photoDataUrl;
    }

    public String getExperiencesJson() {
        return experiencesJson;
    }

    public void setExperiencesJson(String experiencesJson) {
        this.experiencesJson = experiencesJson;
    }

    public String getFormationsJson() {
        return formationsJson;
    }

    public void setFormationsJson(String formationsJson) {
        this.formationsJson = formationsJson;
    }

    public String getCompetencesJson() {
        return competencesJson;
    }

    public void setCompetencesJson(String competencesJson) {
        this.competencesJson = competencesJson;
    }

    public String getCompetencesHumainesJson() {
        return competencesHumainesJson;
    }

    public void setCompetencesHumainesJson(String competencesHumainesJson) {
        this.competencesHumainesJson = competencesHumainesJson;
    }

    public String getProjetsJson() {
        return projetsJson;
    }

    public void setProjetsJson(String projetsJson) {
        this.projetsJson = projetsJson;
    }

    public String getLanguesJson() {
        return languesJson;
    }

    public void setLanguesJson(String languesJson) {
        this.languesJson = languesJson;
    }

    public String getCertificationsJson() {
        return certificationsJson;
    }

    public void setCertificationsJson(String certificationsJson) {
        this.certificationsJson = certificationsJson;
    }
}
