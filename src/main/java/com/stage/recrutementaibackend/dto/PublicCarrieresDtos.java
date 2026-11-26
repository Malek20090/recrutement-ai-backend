package com.stage.recrutementaibackend.dto;

import java.util.List;

/**
 * Fonctionnalité ajoutée : page publique "Carrières" (sans authentification).
 * Ces DTOs sont volontairement plus restreints que EntrepriseDtos /
 * OffreDtos : ils n'exposent jamais les coordonnées de contact internes
 * (contactNom/contactEmail/contactTelephone/contactPoste) qui, côté
 * authentifié, sont renvoyées à tout utilisateur connecté. Rien n'y est
 * inventé — chaque champ vient tel quel de l'entité correspondante.
 */
public class PublicCarrieresDtos {

    public static class PublicEntrepriseDto {
        private Long id;
        private String nom;
        private String logoUrl;
        private String secteur;
        private String siteWeb;
        private String localisation;
        private String description;
        private String taille;
        private Integer anneeCreation;
        private Integer employeeCount;
        private String coverImageUrl;
        private List<String> technologies;
        private String linkedinUrl;
        private String facebookUrl;
        private String instagramUrl;
        private String twitterUrl;
        private int offresActivesCount;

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

        public String getLogoUrl() {
            return logoUrl;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }

        public String getSecteur() {
            return secteur;
        }

        public void setSecteur(String secteur) {
            this.secteur = secteur;
        }

        public String getSiteWeb() {
            return siteWeb;
        }

        public void setSiteWeb(String siteWeb) {
            this.siteWeb = siteWeb;
        }

        public String getLocalisation() {
            return localisation;
        }

        public void setLocalisation(String localisation) {
            this.localisation = localisation;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getTaille() {
            return taille;
        }

        public void setTaille(String taille) {
            this.taille = taille;
        }

        public Integer getAnneeCreation() {
            return anneeCreation;
        }

        public void setAnneeCreation(Integer anneeCreation) {
            this.anneeCreation = anneeCreation;
        }

        public Integer getEmployeeCount() {
            return employeeCount;
        }

        public void setEmployeeCount(Integer employeeCount) {
            this.employeeCount = employeeCount;
        }

        public String getCoverImageUrl() {
            return coverImageUrl;
        }

        public void setCoverImageUrl(String coverImageUrl) {
            this.coverImageUrl = coverImageUrl;
        }

        public List<String> getTechnologies() {
            return technologies;
        }

        public void setTechnologies(List<String> technologies) {
            this.technologies = technologies;
        }

        public String getLinkedinUrl() {
            return linkedinUrl;
        }

        public void setLinkedinUrl(String linkedinUrl) {
            this.linkedinUrl = linkedinUrl;
        }

        public String getFacebookUrl() {
            return facebookUrl;
        }

        public void setFacebookUrl(String facebookUrl) {
            this.facebookUrl = facebookUrl;
        }

        public String getInstagramUrl() {
            return instagramUrl;
        }

        public void setInstagramUrl(String instagramUrl) {
            this.instagramUrl = instagramUrl;
        }

        public String getTwitterUrl() {
            return twitterUrl;
        }

        public void setTwitterUrl(String twitterUrl) {
            this.twitterUrl = twitterUrl;
        }

        public int getOffresActivesCount() {
            return offresActivesCount;
        }

        public void setOffresActivesCount(int offresActivesCount) {
            this.offresActivesCount = offresActivesCount;
        }
    }

    public static class PublicOffreDto {
        private Long id;
        private String titre;
        private String description;
        private String ville;
        private String typeContrat;
        private String modeTravail;
        private String niveauExperience;
        private Integer experienceMinAnnees;
        private String niveauEtudes;
        private Double salaireMin;
        private Double salaireMax;
        private String datePublication;
        private String reference;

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

        public String getVille() {
            return ville;
        }

        public void setVille(String ville) {
            this.ville = ville;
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

        public String getDatePublication() {
            return datePublication;
        }

        public void setDatePublication(String datePublication) {
            this.datePublication = datePublication;
        }

        public String getReference() {
            return reference;
        }

        public void setReference(String reference) {
            this.reference = reference;
        }
    }
}
