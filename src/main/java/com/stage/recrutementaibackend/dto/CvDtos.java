package com.stage.recrutementaibackend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.List;

public final class CvDtos {

    private CvDtos() {
    }

    public static class ExperienceDto {
        private String poste;
        private String entreprise;
        private String lieu;
        private String typeContrat;
        private String dateDebutMois;
        private String dateDebutAnnee;
        private String dateFinMois;
        private String dateFinAnnee;
        private boolean enCours;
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

        public boolean isEnCours() {
            return enCours;
        }

        public void setEnCours(boolean enCours) {
            this.enCours = enCours;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

    public static class FormationDto {
        private String diplome;
        private String etablissement;
        private String domaine;
        private String niveau;
        private String dateDebutMois;
        private String dateDebutAnnee;
        private String dateFinMois;
        private String dateFinAnnee;
        private boolean enCours;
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

        public boolean isEnCours() {
            return enCours;
        }

        public void setEnCours(boolean enCours) {
            this.enCours = enCours;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

    public static class CompetenceCvDto {
        private String nom;
        private Integer niveau;

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public Integer getNiveau() {
            return niveau;
        }

        public void setNiveau(Integer niveau) {
            this.niveau = niveau;
        }
    }

    public static class ProjetDto {
        private String titre;
        private String description;
        private String lien;
        private String technologies;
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

        public String getTechnologies() {
            return technologies;
        }

        public void setTechnologies(String technologies) {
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

    public static class LangueDto {
        private String langue;
        private String niveau;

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
    }

    public static class CertificationDto {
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

    public static class CvProfilRequest {
        private String titreProfessionnel;
        private String localisation;
        private LocalDate dateNaissance;
        private String linkedin;
        private String github;
        private String aPropos;
        private String photoDataUrl;
        private List<ExperienceDto> experiences;
        private List<FormationDto> formations;
        private List<CompetenceCvDto> competences;
        private List<String> competencesHumaines;
        private List<ProjetDto> projets;
        private List<LangueDto> langues;
        private List<String> interets;
        private List<CertificationDto> certifications;
        private String permisConduire;
        private String disponibilite;

        public List<CertificationDto> getCertifications() {
            return certifications;
        }

        public void setCertifications(List<CertificationDto> certifications) {
            this.certifications = certifications;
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

        public List<String> getCompetencesHumaines() {
            return competencesHumaines;
        }

        public void setCompetencesHumaines(List<String> competencesHumaines) {
            this.competencesHumaines = competencesHumaines;
        }

        public List<String> getInterets() {
            return interets;
        }

        public void setInterets(List<String> interets) {
            this.interets = interets;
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

        public List<ExperienceDto> getExperiences() {
            return experiences;
        }

        public void setExperiences(List<ExperienceDto> experiences) {
            this.experiences = experiences;
        }

        public List<FormationDto> getFormations() {
            return formations;
        }

        public void setFormations(List<FormationDto> formations) {
            this.formations = formations;
        }

        public List<CompetenceCvDto> getCompetences() {
            return competences;
        }

        public void setCompetences(List<CompetenceCvDto> competences) {
            this.competences = competences;
        }

        public List<ProjetDto> getProjets() {
            return projets;
        }

        public void setProjets(List<ProjetDto> projets) {
            this.projets = projets;
        }

        public List<LangueDto> getLangues() {
            return langues;
        }

        public void setLangues(List<LangueDto> langues) {
            this.langues = langues;
        }
    }

    public static class CvProfilResponse {
        private Long id;
        private String prenom;
        private String nom;
        private String email;
        private String telephone;
        private String titreProfessionnel;
        private String localisation;
        private LocalDate dateNaissance;
        private String linkedin;
        private String github;
        private String aPropos;
        private String photoDataUrl;
        private List<ExperienceDto> experiences;
        private List<FormationDto> formations;
        private List<CompetenceCvDto> competences;
        private List<String> competencesHumaines;
        private List<ProjetDto> projets;
        private List<LangueDto> langues;
        private List<String> interets;
        private List<CertificationDto> certifications;
        private String permisConduire;
        private String disponibilite;

        public List<CertificationDto> getCertifications() {
            return certifications;
        }

        public void setCertifications(List<CertificationDto> certifications) {
            this.certifications = certifications;
        }

        public List<String> getCompetencesHumaines() {
            return competencesHumaines;
        }

        public void setCompetencesHumaines(List<String> competencesHumaines) {
            this.competencesHumaines = competencesHumaines;
        }

        public List<String> getInterets() {
            return interets;
        }

        public void setInterets(List<String> interets) {
            this.interets = interets;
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

        public String getPrenom() {
            return prenom;
        }

        public void setPrenom(String prenom) {
            this.prenom = prenom;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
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

        public List<ExperienceDto> getExperiences() {
            return experiences;
        }

        public void setExperiences(List<ExperienceDto> experiences) {
            this.experiences = experiences;
        }

        public List<FormationDto> getFormations() {
            return formations;
        }

        public void setFormations(List<FormationDto> formations) {
            this.formations = formations;
        }

        public List<CompetenceCvDto> getCompetences() {
            return competences;
        }

        public void setCompetences(List<CompetenceCvDto> competences) {
            this.competences = competences;
        }

        public List<ProjetDto> getProjets() {
            return projets;
        }

        public void setProjets(List<ProjetDto> projets) {
            this.projets = projets;
        }

        public List<LangueDto> getLangues() {
            return langues;
        }

        public void setLangues(List<LangueDto> langues) {
            this.langues = langues;
        }
    }
}
