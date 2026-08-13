package com.stage.recrutementaibackend.dto;

import java.util.List;

public final class CvAiDtos {

    private CvAiDtos() {
    }

    public static class DetectedPersonalInfo {
        private String titreProfessionnel;
        private String localisation;
        private String telephone;
        private String email;
        private String linkedin;
        private String github;
        private String portfolio;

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

        public String getTelephone() {
            return telephone;
        }

        public void setTelephone(String telephone) {
            this.telephone = telephone;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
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

        public String getPortfolio() {
            return portfolio;
        }

        public void setPortfolio(String portfolio) {
            this.portfolio = portfolio;
        }
    }

    public static class DetectedExperience {
        private String poste;
        private String entreprise;
        private String lieu;
        private String typeContrat;
        private String dateDebutMois;
        private String dateDebutAnnee;
        private String dateFinMois;
        private String dateFinAnnee;
        private Boolean enCours;
        private List<String> missions;
        private List<String> technologies;
        private Boolean correspondExistante;

        public String getPoste() {
            return poste;
        }

        public void setPoste(String poste) {
            this.poste = poste;
        }

        public String getEntreprise() {
            return entreprise;
        }

        public void setEntreprise(String entreprise) {
            this.entreprise = entreprise;
        }

        public String getLieu() {
            return lieu;
        }

        public void setLieu(String lieu) {
            this.lieu = lieu;
        }

        public String getTypeContrat() {
            return typeContrat;
        }

        public void setTypeContrat(String typeContrat) {
            this.typeContrat = typeContrat;
        }

        public String getDateDebutMois() {
            return dateDebutMois;
        }

        public void setDateDebutMois(String dateDebutMois) {
            this.dateDebutMois = dateDebutMois;
        }

        public String getDateDebutAnnee() {
            return dateDebutAnnee;
        }

        public void setDateDebutAnnee(String dateDebutAnnee) {
            this.dateDebutAnnee = dateDebutAnnee;
        }

        public String getDateFinMois() {
            return dateFinMois;
        }

        public void setDateFinMois(String dateFinMois) {
            this.dateFinMois = dateFinMois;
        }

        public String getDateFinAnnee() {
            return dateFinAnnee;
        }

        public void setDateFinAnnee(String dateFinAnnee) {
            this.dateFinAnnee = dateFinAnnee;
        }

        public Boolean getEnCours() {
            return enCours;
        }

        public void setEnCours(Boolean enCours) {
            this.enCours = enCours;
        }

        public List<String> getMissions() {
            return missions;
        }

        public void setMissions(List<String> missions) {
            this.missions = missions;
        }

        public List<String> getTechnologies() {
            return technologies;
        }

        public void setTechnologies(List<String> technologies) {
            this.technologies = technologies;
        }

        public Boolean getCorrespondExistante() {
            return correspondExistante;
        }

        public void setCorrespondExistante(Boolean correspondExistante) {
            this.correspondExistante = correspondExistante;
        }
    }

    public static class DetectedEducation {
        private String diplome;
        private String etablissement;
        private String domaine;
        private String niveau;
        private String dateDebutMois;
        private String dateDebutAnnee;
        private String dateFinMois;
        private String dateFinAnnee;
        private Boolean enCours;
        private String description;

        public String getDiplome() {
            return diplome;
        }

        public void setDiplome(String diplome) {
            this.diplome = diplome;
        }

        public String getEtablissement() {
            return etablissement;
        }

        public void setEtablissement(String etablissement) {
            this.etablissement = etablissement;
        }

        public String getDomaine() {
            return domaine;
        }

        public void setDomaine(String domaine) {
            this.domaine = domaine;
        }

        public String getNiveau() {
            return niveau;
        }

        public void setNiveau(String niveau) {
            this.niveau = niveau;
        }

        public String getDateDebutMois() {
            return dateDebutMois;
        }

        public void setDateDebutMois(String dateDebutMois) {
            this.dateDebutMois = dateDebutMois;
        }

        public String getDateDebutAnnee() {
            return dateDebutAnnee;
        }

        public void setDateDebutAnnee(String dateDebutAnnee) {
            this.dateDebutAnnee = dateDebutAnnee;
        }

        public String getDateFinMois() {
            return dateFinMois;
        }

        public void setDateFinMois(String dateFinMois) {
            this.dateFinMois = dateFinMois;
        }

        public String getDateFinAnnee() {
            return dateFinAnnee;
        }

        public void setDateFinAnnee(String dateFinAnnee) {
            this.dateFinAnnee = dateFinAnnee;
        }

        public Boolean getEnCours() {
            return enCours;
        }

        public void setEnCours(Boolean enCours) {
            this.enCours = enCours;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

    public static class DetectedSkill {
        private String nom;
        private String categorie;
        private Integer niveau;

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getCategorie() {
            return categorie;
        }

        public void setCategorie(String categorie) {
            this.categorie = categorie;
        }

        public Integer getNiveau() {
            return niveau;
        }

        public void setNiveau(Integer niveau) {
            this.niveau = niveau;
        }
    }

    public static class DetectedProject {
        private String titre;
        private String description;
        private String lien;
        private List<String> technologies;
        private String dateMois;
        private String dateAnnee;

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

        public String getLien() {
            return lien;
        }

        public void setLien(String lien) {
            this.lien = lien;
        }

        public List<String> getTechnologies() {
            return technologies;
        }

        public void setTechnologies(List<String> technologies) {
            this.technologies = technologies;
        }

        public String getDateMois() {
            return dateMois;
        }

        public void setDateMois(String dateMois) {
            this.dateMois = dateMois;
        }

        public String getDateAnnee() {
            return dateAnnee;
        }

        public void setDateAnnee(String dateAnnee) {
            this.dateAnnee = dateAnnee;
        }
    }

    public static class DetectedLanguage {
        private String langue;
        private String niveau;
        private String niveauLabel;

        public String getLangue() {
            return langue;
        }

        public void setLangue(String langue) {
            this.langue = langue;
        }

        public String getNiveau() {
            return niveau;
        }

        public void setNiveau(String niveau) {
            this.niveau = niveau;
        }

        public String getNiveauLabel() {
            return niveauLabel;
        }

        public void setNiveauLabel(String niveauLabel) {
            this.niveauLabel = niveauLabel;
        }
    }

    public static class DetectedCertification {
        private String nom;
        private String organisme;
        private String annee;

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getOrganisme() {
            return organisme;
        }

        public void setOrganisme(String organisme) {
            this.organisme = organisme;
        }

        public String getAnnee() {
            return annee;
        }

        public void setAnnee(String annee) {
            this.annee = annee;
        }
    }

    public static class DetectedLink {
        private String type;
        private String url;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }

    public static class DetectedCVData {
        private DetectedPersonalInfo personalInfo;
        private String summary;
        private List<DetectedExperience> experiences = List.of();
        private List<DetectedEducation> education = List.of();
        private List<DetectedSkill> technicalSkills = List.of();
        private List<DetectedSkill> softSkills = List.of();
        private List<DetectedProject> projects = List.of();
        private List<DetectedLanguage> languages = List.of();
        private List<DetectedCertification> certifications = List.of();
        private List<DetectedLink> links = List.of();

        public DetectedPersonalInfo getPersonalInfo() {
            return personalInfo;
        }

        public void setPersonalInfo(DetectedPersonalInfo personalInfo) {
            this.personalInfo = personalInfo;
        }

        public String getSummary() {
            return summary;
        }

        public void setSummary(String summary) {
            this.summary = summary;
        }

        public List<DetectedExperience> getExperiences() {
            return experiences;
        }

        public void setExperiences(List<DetectedExperience> experiences) {
            this.experiences = experiences;
        }

        public List<DetectedEducation> getEducation() {
            return education;
        }

        public void setEducation(List<DetectedEducation> education) {
            this.education = education;
        }

        public List<DetectedSkill> getTechnicalSkills() {
            return technicalSkills;
        }

        public void setTechnicalSkills(List<DetectedSkill> technicalSkills) {
            this.technicalSkills = technicalSkills;
        }

        public List<DetectedSkill> getSoftSkills() {
            return softSkills;
        }

        public void setSoftSkills(List<DetectedSkill> softSkills) {
            this.softSkills = softSkills;
        }

        public List<DetectedProject> getProjects() {
            return projects;
        }

        public void setProjects(List<DetectedProject> projects) {
            this.projects = projects;
        }

        public List<DetectedLanguage> getLanguages() {
            return languages;
        }

        public void setLanguages(List<DetectedLanguage> languages) {
            this.languages = languages;
        }

        public List<DetectedCertification> getCertifications() {
            return certifications;
        }

        public void setCertifications(List<DetectedCertification> certifications) {
            this.certifications = certifications;
        }

        public List<DetectedLink> getLinks() {
            return links;
        }

        public void setLinks(List<DetectedLink> links) {
            this.links = links;
        }
    }

    public static class ChatTurn {
        private String role;
        private String content;

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    public static class CvAiAnalyzeRequest {
        private String text;
        private List<ChatTurn> history = List.of();

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public List<ChatTurn> getHistory() {
            return history;
        }

        public void setHistory(List<ChatTurn> history) {
            this.history = history;
        }
    }

    public static class CvAiAnalyzeResponse {
        private DetectedCVData detectedData;
        private List<String> warnings = List.of();
        private List<String> suggestions = List.of();
        private String message;
        private int itemsDetectedCount;

        public DetectedCVData getDetectedData() {
            return detectedData;
        }

        public void setDetectedData(DetectedCVData detectedData) {
            this.detectedData = detectedData;
        }

        public List<String> getWarnings() {
            return warnings;
        }

        public void setWarnings(List<String> warnings) {
            this.warnings = warnings;
        }

        public List<String> getSuggestions() {
            return suggestions;
        }

        public void setSuggestions(List<String> suggestions) {
            this.suggestions = suggestions;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public int getItemsDetectedCount() {
            return itemsDetectedCount;
        }

        public void setItemsDetectedCount(int itemsDetectedCount) {
            this.itemsDetectedCount = itemsDetectedCount;
        }
    }

    public static class CvAiRewriteRequest {
        private String text;
        private String context;

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getContext() {
            return context;
        }

        public void setContext(String context) {
            this.context = context;
        }
    }

    public static class CvAiRewriteResponse {
        private String original;
        private String suggestion;

        public CvAiRewriteResponse() {
        }

        public CvAiRewriteResponse(String original, String suggestion) {
            this.original = original;
            this.suggestion = suggestion;
        }

        public String getOriginal() {
            return original;
        }

        public void setOriginal(String original) {
            this.original = original;
        }

        public String getSuggestion() {
            return suggestion;
        }

        public void setSuggestion(String suggestion) {
            this.suggestion = suggestion;
        }
    }

    public static class CvAiBulletsRequest {
        private String poste;
        private String entreprise;
        private String description;

        public String getPoste() {
            return poste;
        }

        public void setPoste(String poste) {
            this.poste = poste;
        }

        public String getEntreprise() {
            return entreprise;
        }

        public void setEntreprise(String entreprise) {
            this.entreprise = entreprise;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

    public static class CvAiBulletsResponse {
        private List<String> bullets = List.of();

        public CvAiBulletsResponse() {
        }

        public CvAiBulletsResponse(List<String> bullets) {
            this.bullets = bullets;
        }

        public List<String> getBullets() {
            return bullets;
        }

        public void setBullets(List<String> bullets) {
            this.bullets = bullets;
        }
    }

    public static class CvAiSummaryResponse {
        private List<String> suggestions = List.of();

        public CvAiSummaryResponse() {
        }

        public CvAiSummaryResponse(List<String> suggestions) {
            this.suggestions = suggestions;
        }

        public List<String> getSuggestions() {
            return suggestions;
        }

        public void setSuggestions(List<String> suggestions) {
            this.suggestions = suggestions;
        }
    }
}
