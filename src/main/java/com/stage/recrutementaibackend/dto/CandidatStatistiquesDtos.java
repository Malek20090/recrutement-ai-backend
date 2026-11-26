package com.stage.recrutementaibackend.dto;

import java.util.List;

/**
 * DTO du tableau de bord "Statistiques" / "Tableaux de bord" côté candidat.
 *
 * Toutes les valeurs sont calculées par CandidatStatistiquesService à partir
 * des données réellement enregistrées pour le candidat connecté
 * (Candidature, AlerteEmploi, SignalementProbleme, Offre) — jamais
 * inventées. Le score de compatibilité moyen s'appuie sur MatchingService
 * (algorithme déterministe, sans appel IA externe), recalculé à la volée
 * pour chaque candidature encore associée à une offre existante.
 */
public final class CandidatStatistiquesDtos {

    private CandidatStatistiquesDtos() {
    }

    public static class CandidatKpisDto {
        private long totalCandidatures;
        private long candidaturesEnCours;
        private long entretiensObtenus;
        private double tauxReponse;
        private Integer scoreMoyen;

        public long getTotalCandidatures() {
            return totalCandidatures;
        }

        public void setTotalCandidatures(long totalCandidatures) {
            this.totalCandidatures = totalCandidatures;
        }

        public long getCandidaturesEnCours() {
            return candidaturesEnCours;
        }

        public void setCandidaturesEnCours(long candidaturesEnCours) {
            this.candidaturesEnCours = candidaturesEnCours;
        }

        public long getEntretiensObtenus() {
            return entretiensObtenus;
        }

        public void setEntretiensObtenus(long entretiensObtenus) {
            this.entretiensObtenus = entretiensObtenus;
        }

        public double getTauxReponse() {
            return tauxReponse;
        }

        public void setTauxReponse(double tauxReponse) {
            this.tauxReponse = tauxReponse;
        }

        public Integer getScoreMoyen() {
            return scoreMoyen;
        }

        public void setScoreMoyen(Integer scoreMoyen) {
            this.scoreMoyen = scoreMoyen;
        }
    }

    public static class RepartitionStatutDto {
        private String cle;
        private String libelle;
        private long valeur;
        private double pourcentage;

        public String getCle() {
            return cle;
        }

        public void setCle(String cle) {
            this.cle = cle;
        }

        public String getLibelle() {
            return libelle;
        }

        public void setLibelle(String libelle) {
            this.libelle = libelle;
        }

        public long getValeur() {
            return valeur;
        }

        public void setValeur(long valeur) {
            this.valeur = valeur;
        }

        public double getPourcentage() {
            return pourcentage;
        }

        public void setPourcentage(double pourcentage) {
            this.pourcentage = pourcentage;
        }
    }

    public static class EvolutionPointDto {
        private String label;
        private String dateIso;
        private long candidatures;

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public String getDateIso() {
            return dateIso;
        }

        public void setDateIso(String dateIso) {
            this.dateIso = dateIso;
        }

        public long getCandidatures() {
            return candidatures;
        }

        public void setCandidatures(long candidatures) {
            this.candidatures = candidatures;
        }
    }

    public static class TopEntrepriseDto {
        private String nom;
        private long candidatures;

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public long getCandidatures() {
            return candidatures;
        }

        public void setCandidatures(long candidatures) {
            this.candidatures = candidatures;
        }
    }

    public static class ActiviteDto {
        private String type;
        private String texte;
        private String dateIso;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getTexte() {
            return texte;
        }

        public void setTexte(String texte) {
            this.texte = texte;
        }

        public String getDateIso() {
            return dateIso;
        }

        public void setDateIso(String dateIso) {
            this.dateIso = dateIso;
        }
    }

    public static class CandidatDashboardResponse {
        private CandidatKpisDto kpis;
        private List<RepartitionStatutDto> repartitionParStatut;
        private List<EvolutionPointDto> evolution;
        private List<TopEntrepriseDto> topEntreprises;
        private List<ActiviteDto> activiteRecente;
        private long alertesActives;
        private long signalementsEnCours;
        private long offresDisponibles;

        public CandidatKpisDto getKpis() {
            return kpis;
        }

        public void setKpis(CandidatKpisDto kpis) {
            this.kpis = kpis;
        }

        public List<RepartitionStatutDto> getRepartitionParStatut() {
            return repartitionParStatut;
        }

        public void setRepartitionParStatut(List<RepartitionStatutDto> repartitionParStatut) {
            this.repartitionParStatut = repartitionParStatut;
        }

        public List<EvolutionPointDto> getEvolution() {
            return evolution;
        }

        public void setEvolution(List<EvolutionPointDto> evolution) {
            this.evolution = evolution;
        }

        public List<TopEntrepriseDto> getTopEntreprises() {
            return topEntreprises;
        }

        public void setTopEntreprises(List<TopEntrepriseDto> topEntreprises) {
            this.topEntreprises = topEntreprises;
        }

        public List<ActiviteDto> getActiviteRecente() {
            return activiteRecente;
        }

        public void setActiviteRecente(List<ActiviteDto> activiteRecente) {
            this.activiteRecente = activiteRecente;
        }

        public long getAlertesActives() {
            return alertesActives;
        }

        public void setAlertesActives(long alertesActives) {
            this.alertesActives = alertesActives;
        }

        public long getSignalementsEnCours() {
            return signalementsEnCours;
        }

        public void setSignalementsEnCours(long signalementsEnCours) {
            this.signalementsEnCours = signalementsEnCours;
        }

        public long getOffresDisponibles() {
            return offresDisponibles;
        }

        public void setOffresDisponibles(long offresDisponibles) {
            this.offresDisponibles = offresDisponibles;
        }
    }
}
