package com.stage.recrutementaibackend.dto;

import java.util.List;

public final class OffreDtos {

    private OffreDtos() {
    }

    public static class EntrepriseDto {
        private Long id;
        private String nom;
        private String logoUrl;
        private String secteur;
        private String siteWeb;
        private String localisation;
        private String description;
        private String taille;
        private Integer anneeCreation;
        private String contactNom;
        private String contactEmail;
        private String contactTelephone;
        private String contactPoste;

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

        public String getContactNom() {
            return contactNom;
        }

        public void setContactNom(String contactNom) {
            this.contactNom = contactNom;
        }

        public String getContactEmail() {
            return contactEmail;
        }

        public void setContactEmail(String contactEmail) {
            this.contactEmail = contactEmail;
        }

        public String getContactTelephone() {
            return contactTelephone;
        }

        public void setContactTelephone(String contactTelephone) {
            this.contactTelephone = contactTelephone;
        }

        public String getContactPoste() {
            return contactPoste;
        }

        public void setContactPoste(String contactPoste) {
            this.contactPoste = contactPoste;
        }
    }

    public static class LangueRequiseDto {
        private String langue;
        private String niveauMin;

        public LangueRequiseDto() {
        }

        public LangueRequiseDto(String langue, String niveauMin) {
            this.langue = langue;
            this.niveauMin = niveauMin;
        }

        public String getLangue() {
            return langue;
        }

        public void setLangue(String langue) {
            this.langue = langue;
        }

        public String getNiveauMin() {
            return niveauMin;
        }

        public void setNiveauMin(String niveauMin) {
            this.niveauMin = niveauMin;
        }
    }

    public static class OffreResponse {
        private Long id;
        private String titre;
        private String description;
        private EntrepriseDto entreprise;
        private String ville;
        private Double salaire;
        private Double salaireMin;
        private Double salaireMax;
        private String datePublication;
        private String typeContrat;
        private String modeTravail;
        private String niveauExperience;
        private Integer experienceMinAnnees;
        private String niveauEtudes;
        private List<String> responsabilites = List.of();
        private List<String> prerequis = List.of();
        private List<String> competencesObligatoires = List.of();
        private List<String> competencesSouhaitees = List.of();
        private List<LangueRequiseDto> languesRequises = List.of();
        private List<String> avantages = List.of();
        private String dateExpiration;
        private String reference;
        private String statut;
        private int nombreCandidatures;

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

        public EntrepriseDto getEntreprise() {
            return entreprise;
        }

        public void setEntreprise(EntrepriseDto entreprise) {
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

        public List<String> getResponsabilites() {
            return responsabilites;
        }

        public void setResponsabilites(List<String> responsabilites) {
            this.responsabilites = responsabilites;
        }

        public List<String> getPrerequis() {
            return prerequis;
        }

        public void setPrerequis(List<String> prerequis) {
            this.prerequis = prerequis;
        }

        public List<String> getCompetencesObligatoires() {
            return competencesObligatoires;
        }

        public void setCompetencesObligatoires(List<String> competencesObligatoires) {
            this.competencesObligatoires = competencesObligatoires;
        }

        public List<String> getCompetencesSouhaitees() {
            return competencesSouhaitees;
        }

        public void setCompetencesSouhaitees(List<String> competencesSouhaitees) {
            this.competencesSouhaitees = competencesSouhaitees;
        }

        public List<LangueRequiseDto> getLanguesRequises() {
            return languesRequises;
        }

        public void setLanguesRequises(List<LangueRequiseDto> languesRequises) {
            this.languesRequises = languesRequises;
        }

        public List<String> getAvantages() {
            return avantages;
        }

        public void setAvantages(List<String> avantages) {
            this.avantages = avantages;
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

        public int getNombreCandidatures() {
            return nombreCandidatures;
        }

        public void setNombreCandidatures(int nombreCandidatures) {
            this.nombreCandidatures = nombreCandidatures;
        }
    }

    public static class OffreRequest {
        private String titre;
        private String description;
        private EntrepriseDto entreprise;
        private String ville;
        private Double salaire;
        private Double salaireMin;
        private Double salaireMax;
        private String datePublication;
        private String typeContrat;
        private String modeTravail;
        private String niveauExperience;
        private Integer experienceMinAnnees;
        private String niveauEtudes;
        private List<String> responsabilites = List.of();
        private List<String> prerequis = List.of();
        private List<String> competencesObligatoires = List.of();
        private List<String> competencesSouhaitees = List.of();
        private List<LangueRequiseDto> languesRequises = List.of();
        private List<String> avantages = List.of();
        private String dateExpiration;
        private String reference;
        private String statut;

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

        public EntrepriseDto getEntreprise() {
            return entreprise;
        }

        public void setEntreprise(EntrepriseDto entreprise) {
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

        public List<String> getResponsabilites() {
            return responsabilites;
        }

        public void setResponsabilites(List<String> responsabilites) {
            this.responsabilites = responsabilites;
        }

        public List<String> getPrerequis() {
            return prerequis;
        }

        public void setPrerequis(List<String> prerequis) {
            this.prerequis = prerequis;
        }

        public List<String> getCompetencesObligatoires() {
            return competencesObligatoires;
        }

        public void setCompetencesObligatoires(List<String> competencesObligatoires) {
            this.competencesObligatoires = competencesObligatoires;
        }

        public List<String> getCompetencesSouhaitees() {
            return competencesSouhaitees;
        }

        public void setCompetencesSouhaitees(List<String> competencesSouhaitees) {
            this.competencesSouhaitees = competencesSouhaitees;
        }

        public List<LangueRequiseDto> getLanguesRequises() {
            return languesRequises;
        }

        public void setLanguesRequises(List<LangueRequiseDto> languesRequises) {
            this.languesRequises = languesRequises;
        }

        public List<String> getAvantages() {
            return avantages;
        }

        public void setAvantages(List<String> avantages) {
            this.avantages = avantages;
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

    public static class MatchResultDto {
        private int score;
        private String level;
        private int skillsScore;
        private int experienceScore;
        private int educationScore;
        private int languageScore;
        private int locationScore;
        private List<String> matchedSkills = List.of();
        private List<String> missingSkills = List.of();

        public int getScore() {
            return score;
        }

        public void setScore(int score) {
            this.score = score;
        }

        public String getLevel() {
            return level;
        }

        public void setLevel(String level) {
            this.level = level;
        }

        public int getSkillsScore() {
            return skillsScore;
        }

        public void setSkillsScore(int skillsScore) {
            this.skillsScore = skillsScore;
        }

        public int getExperienceScore() {
            return experienceScore;
        }

        public void setExperienceScore(int experienceScore) {
            this.experienceScore = experienceScore;
        }

        public int getEducationScore() {
            return educationScore;
        }

        public void setEducationScore(int educationScore) {
            this.educationScore = educationScore;
        }

        public int getLanguageScore() {
            return languageScore;
        }

        public void setLanguageScore(int languageScore) {
            this.languageScore = languageScore;
        }

        public int getLocationScore() {
            return locationScore;
        }

        public void setLocationScore(int locationScore) {
            this.locationScore = locationScore;
        }

        public List<String> getMatchedSkills() {
            return matchedSkills;
        }

        public void setMatchedSkills(List<String> matchedSkills) {
            this.matchedSkills = matchedSkills;
        }

        public List<String> getMissingSkills() {
            return missingSkills;
        }

        public void setMissingSkills(List<String> missingSkills) {
            this.missingSkills = missingSkills;
        }
    }
}
