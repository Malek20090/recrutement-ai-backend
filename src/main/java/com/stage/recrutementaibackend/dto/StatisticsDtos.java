package com.stage.recrutementaibackend.dto;

import java.util.List;

/**
 * DTO du tableau de bord "Statistiques globales" (Admin > Statistiques).
 *
 * Toutes les valeurs exposées ici sont calculées par StatisticsService à
 * partir des données réellement enregistrées (Candidat, Candidature, Offre,
 * Entretien, Utilisateur, Entreprise, AuditLog, LoginHistory) sur la plage de
 * dates demandée — jamais inventées ni codées en dur. Quand une donnée du
 * modèle ne permet pas de calculer honnêtement une statistique demandée, la
 * limite est documentée dans le Javadoc de StatisticsService plutôt que
 * comblée par une valeur fictive.
 */
public final class StatisticsDtos {

    private StatisticsDtos() {
    }

    /**
     * Une carte KPI : valeur sur la période, variation par rapport à la
     * période précédente de même durée (null si la période précédente ne
     * contient aucune donnée, pour éviter un pourcentage trompeur), et une
     * mini-série réelle (sparkline) pour la même période.
     */
    public static class KpiDto {
        private long valeur;
        private Double variationPct;
        private String tendance;
        private List<Integer> sparkline;
        private Double secondaireValeur;
        private String secondaireLabel;

        public long getValeur() {
            return valeur;
        }

        public void setValeur(long valeur) {
            this.valeur = valeur;
        }

        public Double getVariationPct() {
            return variationPct;
        }

        public void setVariationPct(Double variationPct) {
            this.variationPct = variationPct;
        }

        public String getTendance() {
            return tendance;
        }

        public void setTendance(String tendance) {
            this.tendance = tendance;
        }

        public List<Integer> getSparkline() {
            return sparkline;
        }

        public void setSparkline(List<Integer> sparkline) {
            this.sparkline = sparkline;
        }

        public Double getSecondaireValeur() {
            return secondaireValeur;
        }

        public void setSecondaireValeur(Double secondaireValeur) {
            this.secondaireValeur = secondaireValeur;
        }

        public String getSecondaireLabel() {
            return secondaireLabel;
        }

        public void setSecondaireLabel(String secondaireLabel) {
            this.secondaireLabel = secondaireLabel;
        }
    }

    public static class KpisDto {
        private KpiDto candidats;
        private KpiDto offres;
        private KpiDto recruteurs;
        private KpiDto entretiens;
        private KpiDto embauches;

        public KpiDto getCandidats() {
            return candidats;
        }

        public void setCandidats(KpiDto candidats) {
            this.candidats = candidats;
        }

        public KpiDto getOffres() {
            return offres;
        }

        public void setOffres(KpiDto offres) {
            this.offres = offres;
        }

        public KpiDto getRecruteurs() {
            return recruteurs;
        }

        public void setRecruteurs(KpiDto recruteurs) {
            this.recruteurs = recruteurs;
        }

        public KpiDto getEntretiens() {
            return entretiens;
        }

        public void setEntretiens(KpiDto entretiens) {
            this.entretiens = entretiens;
        }

        public KpiDto getEmbauches() {
            return embauches;
        }

        public void setEmbauches(KpiDto embauches) {
            this.embauches = embauches;
        }
    }

    public static class EvolutionPointDto {
        private String label;
        private String dateIso;
        private int candidatures;
        private int entretiens;
        private int embauches;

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

        public int getCandidatures() {
            return candidatures;
        }

        public void setCandidatures(int candidatures) {
            this.candidatures = candidatures;
        }

        public int getEntretiens() {
            return entretiens;
        }

        public void setEntretiens(int entretiens) {
            this.entretiens = entretiens;
        }

        public int getEmbauches() {
            return embauches;
        }

        public void setEmbauches(int embauches) {
            this.embauches = embauches;
        }
    }

    public static class EvolutionDto {
        private String granularite;
        private List<EvolutionPointDto> points;

        public String getGranularite() {
            return granularite;
        }

        public void setGranularite(String granularite) {
            this.granularite = granularite;
        }

        public List<EvolutionPointDto> getPoints() {
            return points;
        }

        public void setPoints(List<EvolutionPointDto> points) {
            this.points = points;
        }
    }

    /**
     * Item générique de répartition (donut statuts, type de contrat,
     * compétences les plus recherchées, top entreprises) : réutilisé partout
     * où il s'agit simplement de compter des occurrences réelles et d'en
     * tirer un pourcentage.
     */
    public static class RepartitionItemDto {
        private Long id;
        private String cle;
        private String libelle;
        private long valeur;
        private double pourcentage;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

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

    public static class TopOffreDto {
        private Long id;
        private String titre;
        private Long entrepriseId;
        private String entrepriseNom;
        private long candidatures;
        private String statut;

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

        public long getCandidatures() {
            return candidatures;
        }

        public void setCandidatures(long candidatures) {
            this.candidatures = candidatures;
        }

        public String getStatut() {
            return statut;
        }

        public void setStatut(String statut) {
            this.statut = statut;
        }
    }

    public static class TopRecruteurDto {
        private Long id;
        private String nom;
        private String initiales;
        private Long entrepriseId;
        private String entrepriseNom;
        private long candidaturesTraitees;
        private long entretiensOrganises;
        private long total;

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

        public long getCandidaturesTraitees() {
            return candidaturesTraitees;
        }

        public void setCandidaturesTraitees(long candidaturesTraitees) {
            this.candidaturesTraitees = candidaturesTraitees;
        }

        public long getEntretiensOrganises() {
            return entretiensOrganises;
        }

        public void setEntretiensOrganises(long entretiensOrganises) {
            this.entretiensOrganises = entretiensOrganises;
        }

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }
    }

    public static class FunnelEtapeDto {
        private String cle;
        private String libelle;
        private long valeur;
        private double pourcentageDuTotal;
        private Double pourcentageEtapePrecedente;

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

        public double getPourcentageDuTotal() {
            return pourcentageDuTotal;
        }

        public void setPourcentageDuTotal(double pourcentageDuTotal) {
            this.pourcentageDuTotal = pourcentageDuTotal;
        }

        public Double getPourcentageEtapePrecedente() {
            return pourcentageEtapePrecedente;
        }

        public void setPourcentageEtapePrecedente(Double pourcentageEtapePrecedente) {
            this.pourcentageEtapePrecedente = pourcentageEtapePrecedente;
        }
    }

    public static class ActivitePointDto {
        private String label;
        private int connexions;
        private int actions;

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

        public int getActions() {
            return actions;
        }

        public void setActions(int actions) {
            this.actions = actions;
        }
    }

    /**
     * Texte court généré côté backend à partir de chiffres déjà calculés
     * (jamais par un LLM, jamais inventé) : voir StatisticsService pour le
     * détail des règles déclenchant chaque type d'insight.
     */
    public static class InsightDto {
        private String type;
        private String icone;
        private String titre;
        private String texte;
        private String niveau;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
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

        public String getTexte() {
            return texte;
        }

        public void setTexte(String texte) {
            this.texte = texte;
        }

        public String getNiveau() {
            return niveau;
        }

        public void setNiveau(String niveau) {
            this.niveau = niveau;
        }
    }

    public static class StatisticsMetaDto {
        private String from;
        private String to;
        private String genereLe;
        private List<String> avertissements;

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public String getTo() {
            return to;
        }

        public void setTo(String to) {
            this.to = to;
        }

        public String getGenereLe() {
            return genereLe;
        }

        public void setGenereLe(String genereLe) {
            this.genereLe = genereLe;
        }

        public List<String> getAvertissements() {
            return avertissements;
        }

        public void setAvertissements(List<String> avertissements) {
            this.avertissements = avertissements;
        }
    }

    public static class StatisticsDashboardResponse {
        private StatisticsMetaDto meta;
        private KpisDto kpis;
        private EvolutionDto evolution;
        private List<RepartitionItemDto> repartitionCandidatures;
        private List<RepartitionItemDto> repartitionTypeContrat;
        private List<TopOffreDto> topOffres;
        private List<TopRecruteurDto> topRecruteurs;
        private List<FunnelEtapeDto> funnel;
        private List<ActivitePointDto> activitePlateforme;
        private List<RepartitionItemDto> topEntreprises;
        private List<RepartitionItemDto> competencesTop;
        private List<InsightDto> insights;

        public StatisticsMetaDto getMeta() {
            return meta;
        }

        public void setMeta(StatisticsMetaDto meta) {
            this.meta = meta;
        }

        public KpisDto getKpis() {
            return kpis;
        }

        public void setKpis(KpisDto kpis) {
            this.kpis = kpis;
        }

        public EvolutionDto getEvolution() {
            return evolution;
        }

        public void setEvolution(EvolutionDto evolution) {
            this.evolution = evolution;
        }

        public List<RepartitionItemDto> getRepartitionCandidatures() {
            return repartitionCandidatures;
        }

        public void setRepartitionCandidatures(List<RepartitionItemDto> repartitionCandidatures) {
            this.repartitionCandidatures = repartitionCandidatures;
        }

        public List<RepartitionItemDto> getRepartitionTypeContrat() {
            return repartitionTypeContrat;
        }

        public void setRepartitionTypeContrat(List<RepartitionItemDto> repartitionTypeContrat) {
            this.repartitionTypeContrat = repartitionTypeContrat;
        }

        public List<TopOffreDto> getTopOffres() {
            return topOffres;
        }

        public void setTopOffres(List<TopOffreDto> topOffres) {
            this.topOffres = topOffres;
        }

        public List<TopRecruteurDto> getTopRecruteurs() {
            return topRecruteurs;
        }

        public void setTopRecruteurs(List<TopRecruteurDto> topRecruteurs) {
            this.topRecruteurs = topRecruteurs;
        }

        public List<FunnelEtapeDto> getFunnel() {
            return funnel;
        }

        public void setFunnel(List<FunnelEtapeDto> funnel) {
            this.funnel = funnel;
        }

        public List<ActivitePointDto> getActivitePlateforme() {
            return activitePlateforme;
        }

        public void setActivitePlateforme(List<ActivitePointDto> activitePlateforme) {
            this.activitePlateforme = activitePlateforme;
        }

        public List<RepartitionItemDto> getTopEntreprises() {
            return topEntreprises;
        }

        public void setTopEntreprises(List<RepartitionItemDto> topEntreprises) {
            this.topEntreprises = topEntreprises;
        }

        public List<RepartitionItemDto> getCompetencesTop() {
            return competencesTop;
        }

        public void setCompetencesTop(List<RepartitionItemDto> competencesTop) {
            this.competencesTop = competencesTop;
        }

        public List<InsightDto> getInsights() {
            return insights;
        }

        public void setInsights(List<InsightDto> insights) {
            this.insights = insights;
        }
    }
}
