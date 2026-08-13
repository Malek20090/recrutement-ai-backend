package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "offres")
public class Offre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;

    @Column(length = 1000)
    private String description;

    private String entreprise;

    private String ville;

    private Double salaire;

    private String datePublication;

    @Column(name = "entreprise_id")
    private Long entrepriseId;

    private String typeContrat;

    private String modeTravail;

    private String niveauExperience;

    private Integer experienceMinAnnees;

    private String niveauEtudes;

    @Column(columnDefinition = "LONGTEXT")
    private String responsabilitesJson;

    @Column(columnDefinition = "LONGTEXT")
    private String prerequisJson;

    @Column(columnDefinition = "LONGTEXT")
    private String competencesObligatoiresJson;

    @Column(columnDefinition = "LONGTEXT")
    private String competencesSouhaiteesJson;

    @Column(columnDefinition = "LONGTEXT")
    private String languesRequisesJson;

    @Column(columnDefinition = "LONGTEXT")
    private String avantagesJson;

    private Double salaireMin;

    private Double salaireMax;

    private String dateExpiration;

    private String reference;

    private String statut;

    public Offre() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(String entreprise) {
        this.entreprise = entreprise;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public Double getSalaire() {
        return salaire;
    }

    public void setSalaire(Double salaire) {
        this.salaire = salaire;
    }

    public String getDatePublication() {
        return datePublication;
    }

    public void setDatePublication(String datePublication) {
        this.datePublication = datePublication;
    }

    public Long getEntrepriseId() {
        return entrepriseId;
    }

    public void setEntrepriseId(Long entrepriseId) {
        this.entrepriseId = entrepriseId;
    }

    public String getTypeContrat() {
        return typeContrat;
    }

    public void setTypeContrat(String typeContrat) {
        this.typeContrat = typeContrat;
    }

    public String getModeTravail() {
        return modeTravail;
    }

    public void setModeTravail(String modeTravail) {
        this.modeTravail = modeTravail;
    }

    public String getNiveauExperience() {
        return niveauExperience;
    }

    public void setNiveauExperience(String niveauExperience) {
        this.niveauExperience = niveauExperience;
    }

    public Integer getExperienceMinAnnees() {
        return experienceMinAnnees;
    }

    public void setExperienceMinAnnees(Integer experienceMinAnnees) {
        this.experienceMinAnnees = experienceMinAnnees;
    }

    public String getNiveauEtudes() {
        return niveauEtudes;
    }

    public void setNiveauEtudes(String niveauEtudes) {
        this.niveauEtudes = niveauEtudes;
    }

    public String getResponsabilitesJson() {
        return responsabilitesJson;
    }

    public void setResponsabilitesJson(String responsabilitesJson) {
        this.responsabilitesJson = responsabilitesJson;
    }

    public String getPrerequisJson() {
        return prerequisJson;
    }

    public void setPrerequisJson(String prerequisJson) {
        this.prerequisJson = prerequisJson;
    }

    public String getCompetencesObligatoiresJson() {
        return competencesObligatoiresJson;
    }

    public void setCompetencesObligatoiresJson(String competencesObligatoiresJson) {
        this.competencesObligatoiresJson = competencesObligatoiresJson;
    }

    public String getCompetencesSouhaiteesJson() {
        return competencesSouhaiteesJson;
    }

    public void setCompetencesSouhaiteesJson(String competencesSouhaiteesJson) {
        this.competencesSouhaiteesJson = competencesSouhaiteesJson;
    }

    public String getLanguesRequisesJson() {
        return languesRequisesJson;
    }

    public void setLanguesRequisesJson(String languesRequisesJson) {
        this.languesRequisesJson = languesRequisesJson;
    }

    public String getAvantagesJson() {
        return avantagesJson;
    }

    public void setAvantagesJson(String avantagesJson) {
        this.avantagesJson = avantagesJson;
    }

    public Double getSalaireMin() {
        return salaireMin;
    }

    public void setSalaireMin(Double salaireMin) {
        this.salaireMin = salaireMin;
    }

    public Double getSalaireMax() {
        return salaireMax;
    }

    public void setSalaireMax(Double salaireMax) {
        this.salaireMax = salaireMax;
    }

    public String getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(String dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }
}
