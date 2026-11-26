package com.stage.recrutementaibackend.dto;

import java.util.List;
import java.util.Map;

/**
 * DTO pour les 3 fonctionnalités "intelligentes" de la page Admin >
 * Recruteurs : alertes intelligentes, classement des recruteurs, détection
 * d'activité inhabituelle. Toutes les valeurs exposées sont calculées par
 * des règles métier déterministes côté backend — jamais inventées.
 */
public final class AdminInsightsDtos {

    private AdminInsightsDtos() {
    }

    public static class SmartAlertDto {
        private String id;
        private String type;
        private String niveau;
        private String icone;
        private String titre;
        private String explication;
        private Long recruteurId;
        private String recruteurNom;
        private Long entrepriseId;
        private String entrepriseNom;
        private String date;
        private Map<String, Object> donnees;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getNiveau() {
            return niveau;
        }

        public void setNiveau(String niveau) {
            this.niveau = niveau;
        }

        public String getIcone() {
            return icone;
        }

        public void setIcone(String icone) {
            this.icone = icone;
        }

        public String getTitre() {
            return titre;
        }

        public void setTitre(String titre) {
            this.titre = titre;
        }

        public String getExplication() {
            return explication;
        }

        public void setExplication(String explication) {
            this.explication = explication;
        }

        public Long getRecruteurId() {
            return recruteurId;
        }

        public void setRecruteurId(Long recruteurId) {
            this.recruteurId = recruteurId;
        }

        public String getRecruteurNom() {
            return recruteurNom;
        }

        public void setRecruteurNom(String recruteurNom) {
            this.recruteurNom = recruteurNom;
        }

        public Long getEntrepriseId() {
            return entrepriseId;
        }

        public void setEntrepriseId(Long entrepriseId) {
            this.entrepriseId = entrepriseId;
        }

        public String getEntrepriseNom() {
            return entrepriseNom;
        }

        public void setEntrepriseNom(String entrepriseNom) {
            this.entrepriseNom = entrepriseNom;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public Map<String, Object> getDonnees() {
            return donnees;
        }

        public void setDonnees(Map<String, Object> donnees) {
            this.donnees = donnees;
        }
    }

    public static class SmartAlertsResponse {
        private List<SmartAlertDto> alertes;
        private String genereLe;

        public SmartAlertsResponse() {
        }

        public SmartAlertsResponse(List<SmartAlertDto> alertes, String genereLe) {
            this.alertes = alertes;
            this.genereLe = genereLe;
        }

        public List<SmartAlertDto> getAlertes() {
            return alertes;
        }

        public void setAlertes(List<SmartAlertDto> alertes) {
            this.alertes = alertes;
        }

        public String getGenereLe() {
            return genereLe;
        }

        public void setGenereLe(String genereLe) {
            this.genereLe = genereLe;
        }
    }

    public static class RecruiterRankingEntryDto {
        private int rang;
        private Long recruteurId;
        private String nom;
        private String initiales;
        private Long entrepriseId;
        private String entrepriseNom;
        private double score;
        private Double evolutionPourcent;
        private Map<String, Object> details;

        public int getRang() {
            return rang;
        }

        public void setRang(int rang) {
            this.rang = rang;
        }

        public Long getRecruteurId() {
            return recruteurId;
        }

        public void setRecruteurId(Long recruteurId) {
            this.recruteurId = recruteurId;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getInitiales() {
            return initiales;
        }

        public void setInitiales(String initiales) {
            this.initiales = initiales;
        }

        public Long getEntrepriseId() {
            return entrepriseId;
        }

        public void setEntrepriseId(Long entrepriseId) {
            this.entrepriseId = entrepriseId;
        }

        public String getEntrepriseNom() {
            return entrepriseNom;
        }

        public void setEntrepriseNom(String entrepriseNom) {
            this.entrepriseNom = entrepriseNom;
        }

        public double getScore() {
            return score;
        }

        public void setScore(double score) {
            this.score = score;
        }

        public Double getEvolutionPourcent() {
            return evolutionPourcent;
        }

        public void setEvolutionPourcent(Double evolutionPourcent) {
            this.evolutionPourcent = evolutionPourcent;
        }

        public Map<String, Object> getDetails() {
            return details;
        }

        public void setDetails(Map<String, Object> details) {
            this.details = details;
        }
    }

    public static class RecruiterRankingResponse {
        private String periode;
        private List<RecruiterRankingEntryDto> classement;

        public RecruiterRankingResponse() {
        }

        public RecruiterRankingResponse(String periode, List<RecruiterRankingEntryDto> classement) {
            this.periode = periode;
            this.classement = classement;
        }

        public String getPeriode() {
            return periode;
        }

        public void setPeriode(String periode) {
            this.periode = periode;
        }

        public List<RecruiterRankingEntryDto> getClassement() {
            return classement;
        }

        public void setClassement(List<RecruiterRankingEntryDto> classement) {
            this.classement = classement;
        }
    }

    public static class SecurityAnomalyDto {
        private String id;
        private String type;
        private String niveau;
        private Long utilisateurId;
        private String utilisateurNom;
        private String description;
        private String date;
        private Map<String, Object> donnees;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getNiveau() {
            return niveau;
        }

        public void setNiveau(String niveau) {
            this.niveau = niveau;
        }

        public Long getUtilisateurId() {
            return utilisateurId;
        }

        public void setUtilisateurId(Long utilisateurId) {
            this.utilisateurId = utilisateurId;
        }

        public String getUtilisateurNom() {
            return utilisateurNom;
        }

        public void setUtilisateurNom(String utilisateurNom) {
            this.utilisateurNom = utilisateurNom;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public Map<String, Object> getDonnees() {
            return donnees;
        }

        public void setDonnees(Map<String, Object> donnees) {
            this.donnees = donnees;
        }
    }

    public static class SecurityAnomaliesResponse {
        private List<SecurityAnomalyDto> anomalies;
        private String genereLe;

        public SecurityAnomaliesResponse() {
        }

        public SecurityAnomaliesResponse(List<SecurityAnomalyDto> anomalies, String genereLe) {
            this.anomalies = anomalies;
            this.genereLe = genereLe;
        }

        public List<SecurityAnomalyDto> getAnomalies() {
            return anomalies;
        }

        public void setAnomalies(List<SecurityAnomalyDto> anomalies) {
            this.anomalies = anomalies;
        }

        public String getGenereLe() {
            return genereLe;
        }

        public void setGenereLe(String genereLe) {
            this.genereLe = genereLe;
        }
    }

    /**
     * Un point du graphique "Activité des recruteurs" (carte pleine largeur en
     * bas de la page Admin > Recruteurs) : compte réel d'événements pour une
     * période (jour ou mois selon la granularité demandée).
     */
    public static class ActivityTrendPointDto {
        private String label;
        private int connexions;
        private int candidaturesRecues;
        private int entretiens;
        private int decisions;

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public int getConnexions() {
            return connexions;
        }

        public void setConnexions(int connexions) {
            this.connexions = connexions;
        }

        public int getCandidaturesRecues() {
            return candidaturesRecues;
        }

        public void setCandidaturesRecues(int candidaturesRecues) {
            this.candidaturesRecues = candidaturesRecues;
        }

        public int getEntretiens() {
            return entretiens;
        }

        public void setEntretiens(int entretiens) {
            this.entretiens = entretiens;
        }

        public int getDecisions() {
            return decisions;
        }

        public void setDecisions(int decisions) {
            this.decisions = decisions;
        }
    }

    public static class ActivityTrendResponse {
        private String periode;
        private List<ActivityTrendPointDto> points;

        public ActivityTrendResponse() {
        }

        public ActivityTrendResponse(String periode, List<ActivityTrendPointDto> points) {
            this.periode = periode;
            this.points = points;
        }

        public String getPeriode() {
            return periode;
        }

        public void setPeriode(String periode) {
            this.periode = periode;
        }

        public List<ActivityTrendPointDto> getPoints() {
            return points;
        }

        public void setPoints(List<ActivityTrendPointDto> points) {
            this.points = points;
        }
    }
}
