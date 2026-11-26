package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.StatisticsDtos.ActivitePointDto;
import com.stage.recrutementaibackend.dto.StatisticsDtos.EvolutionDto;
import com.stage.recrutementaibackend.dto.StatisticsDtos.EvolutionPointDto;
import com.stage.recrutementaibackend.dto.StatisticsDtos.FunnelEtapeDto;
import com.stage.recrutementaibackend.dto.StatisticsDtos.InsightDto;
import com.stage.recrutementaibackend.dto.StatisticsDtos.KpiDto;
import com.stage.recrutementaibackend.dto.StatisticsDtos.KpisDto;
import com.stage.recrutementaibackend.dto.StatisticsDtos.RepartitionItemDto;
import com.stage.recrutementaibackend.dto.StatisticsDtos.StatisticsDashboardResponse;
import com.stage.recrutementaibackend.dto.StatisticsDtos.StatisticsMetaDto;
import com.stage.recrutementaibackend.dto.StatisticsDtos.TopOffreDto;
import com.stage.recrutementaibackend.dto.StatisticsDtos.TopRecruteurDto;
import com.stage.recrutementaibackend.entity.AuditLog;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.entity.Entreprise;
import com.stage.recrutementaibackend.entity.Entretien;
import com.stage.recrutementaibackend.entity.LoginHistory;
import com.stage.recrutementaibackend.entity.Offre;
import com.stage.recrutementaibackend.entity.Role;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.repository.AuditLogRepository;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.EntrepriseRepository;
import com.stage.recrutementaibackend.repository.EntretienRepository;
import com.stage.recrutementaibackend.repository.LoginHistoryRepository;
import com.stage.recrutementaibackend.repository.OffreRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Calcule le tableau de bord "Statistiques globales" (Admin > Statistiques).
 *
 * Règle absolue de ce service, identique à celle déjà appliquée à
 * SmartAlertService/RecruiterRankingService/ActivityTrendService : chaque
 * chiffre provient d'un comptage déterministe sur des données réellement
 * enregistrées. Rien n'est inventé ni codé en dur ; quand une statistique de
 * la maquette d'origine ne peut pas être calculée honnêtement avec le modèle
 * de données actuel, elle est remplacée par une alternative réelle plutôt que
 * simulée (voir "repartitionTypeContrat" à la place d'une source de
 * candidature inexistante, et "competencesTop" à la place d'une carte
 * géographique impossible sans champ de localisation sur Candidat).
 *
 * Choix de conception assumé (aucune ambiguïté possible dans la demande) :
 * les 5 KPI et le graphique d'évolution mesurent l'activité SURVENUE pendant
 * la plage de dates sélectionnée (candidats inscrits, offres publiées,
 * recruteurs créés, entretiens tenus, candidatures acceptées), et non un
 * total cumulé de la plateforme — c'est la seule interprétation qui rend le
 * sélecteur de dates réellement "filtrant", comme demandé.
 *
 * Comme pour ActivityTrendService, "Embauches" est un proxy honnête (statut
 * Candidature = ACCEPTEE) regroupé par la seule date connue (date de dépôt de
 * la candidature), faute de date de décision distincte dans le modèle.
 */
@Service
public class StatisticsService {

    private static final DateTimeFormatter DATE_SIMPLE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final List<String> NOMS_MOIS = List.of(
            "janv.", "févr.", "mars", "avr.", "mai", "juin",
            "juil.", "août", "sept.", "oct.", "nov.", "déc."
    );
    private static final List<String> STATUTS_CANDIDATURE = List.of(
            "NOUVELLE", "PRESELECTIONNEE", "ENTRETIEN", "ACCEPTEE", "REFUSEE"
    );
    private static final Map<String, String> LABELS_STATUT = Map.of(
            "NOUVELLE", "Nouvelle",
            "PRESELECTIONNEE", "Présélectionnée",
            "ENTRETIEN", "Entretien",
            "ACCEPTEE", "Acceptée",
            "REFUSEE", "Refusée"
    );
    private static final int JOURS_PAR_DEFAUT = 30;

    private final CandidatRepository candidatRepository;
    private final CandidatureRepository candidatureRepository;
    private final OffreRepository offreRepository;
    private final EntretienRepository entretienRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final AuditLogRepository auditLogRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final ObjectMapper objectMapper;

    public StatisticsService(
            CandidatRepository candidatRepository,
            CandidatureRepository candidatureRepository,
            OffreRepository offreRepository,
            EntretienRepository entretienRepository,
            UtilisateurRepository utilisateurRepository,
            EntrepriseRepository entrepriseRepository,
            AuditLogRepository auditLogRepository,
            LoginHistoryRepository loginHistoryRepository,
            ObjectMapper objectMapper
    ) {
        this.candidatRepository = candidatRepository;
        this.candidatureRepository = candidatureRepository;
        this.offreRepository = offreRepository;
        this.entretienRepository = entretienRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.auditLogRepository = auditLogRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.objectMapper = objectMapper;
    }

    public StatisticsDashboardResponse getDashboard(LocalDate from, LocalDate to) {
        LocalDate toEff = to != null ? to : LocalDate.now();
        LocalDate fromEff = from != null ? from : toEff.minusDays(JOURS_PAR_DEFAUT - 1);
        if (fromEff.isAfter(toEff)) {
            LocalDate tmp = fromEff;
            fromEff = toEff;
            toEff = tmp;
        }

        long dureeJours = ChronoUnit.DAYS.between(fromEff, toEff) + 1;
        LocalDate prevTo = fromEff.minusDays(1);
        LocalDate prevFrom = prevTo.minusDays(dureeJours - 1);

        List<Candidat> tousCandidats = candidatRepository.findAll();
        List<Candidature> toutesCandidatures = candidatureRepository.findAll();
        List<Offre> toutesOffres = offreRepository.findAll();
        List<Entretien> tousEntretiens = entretienRepository.findAll();
        List<Utilisateur> tousUtilisateurs = utilisateurRepository.findAll();
        List<Entreprise> toutesEntreprises = entrepriseRepository.findAll();
        List<AuditLog> tousAuditLogs = auditLogRepository.findAll();
        List<LoginHistory> tousLogins = loginHistoryRepository.findAll();

        Map<Long, Entreprise> entreprisesParId = toutesEntreprises.stream()
                .collect(Collectors.toMap(Entreprise::getId, e -> e, (a, b) -> a));
        Map<Long, Offre> offresParId = toutesOffres.stream()
                .collect(Collectors.toMap(Offre::getId, o -> o, (a, b) -> a));

        List<Bucket> buckets = construireBuckets(fromEff, toEff);
        String granularite = buckets.isEmpty() ? "jour" : buckets.get(0).granularite;

        List<LocalDate> datesCandidats = tousCandidats.stream()
                .map(this::dateCreationCandidat)
                .filter(Objects::nonNull)
                .toList();
        List<LocalDate> datesOffres = toutesOffres.stream()
                .map(o -> parseDate(o.getDatePublication()))
                .filter(Objects::nonNull)
                .toList();
        List<LocalDate> datesRecruteurs = tousUtilisateurs.stream()
                .filter(u -> u.getRole() == Role.RECRUTEUR && u.getDateCreation() != null)
                .map(u -> u.getDateCreation().toLocalDate())
                .toList();
        List<LocalDate> datesEntretiens = tousEntretiens.stream()
                .map(e -> parseDate(e.getDateEntretien()))
                .filter(Objects::nonNull)
                .toList();
        List<LocalDate> datesCandidaturesToutes = toutesCandidatures.stream()
                .map(c -> parseDate(c.getDateCandidature()))
                .filter(Objects::nonNull)
                .toList();
        List<LocalDate> datesEmbauches = toutesCandidatures.stream()
                .filter(c -> "ACCEPTEE".equalsIgnoreCase(c.getStatut()))
                .map(c -> parseDate(c.getDateCandidature()))
                .filter(Objects::nonNull)
                .toList();

        KpisDto kpis = new KpisDto();
        kpis.setCandidats(construireKpi(datesCandidats, fromEff, toEff, prevFrom, prevTo, buckets));
        kpis.setOffres(construireKpi(datesOffres, fromEff, toEff, prevFrom, prevTo, buckets));
        kpis.setRecruteurs(construireKpi(datesRecruteurs, fromEff, toEff, prevFrom, prevTo, buckets));
        kpis.setEntretiens(construireKpi(datesEntretiens, fromEff, toEff, prevFrom, prevTo, buckets));

        KpiDto embauchesKpi = construireKpi(datesEmbauches, fromEff, toEff, prevFrom, prevTo, buckets);
        long totalCandidaturesPeriode = compterDansIntervalle(datesCandidaturesToutes, fromEff, toEff);
        if (totalCandidaturesPeriode > 0) {
            embauchesKpi.setSecondaireValeur(arrondir1((embauchesKpi.getValeur() * 100.0) / totalCandidaturesPeriode));
            embauchesKpi.setSecondaireLabel("Taux de conversion");
        }
        kpis.setEmbauches(embauchesKpi);

        EvolutionDto evolution = construireEvolution(buckets, granularite, datesCandidaturesToutes, datesEntretiens, datesEmbauches);

        LocalDate fromFiltre = fromEff;
        LocalDate toFiltre = toEff;
        List<Candidature> candidaturesPeriode = toutesCandidatures.stream()
                .filter(c -> {
                    LocalDate d = parseDate(c.getDateCandidature());
                    return d != null && !d.isBefore(fromFiltre) && !d.isAfter(toFiltre);
                })
                .toList();
        List<Offre> offresPeriode = toutesOffres.stream()
                .filter(o -> {
                    LocalDate d = parseDate(o.getDatePublication());
                    return d != null && !d.isBefore(fromFiltre) && !d.isAfter(toFiltre);
                })
                .toList();

        List<RepartitionItemDto> repartitionCandidatures = construireRepartitionStatuts(candidaturesPeriode);
        List<RepartitionItemDto> repartitionTypeContrat = construireRepartitionTypeContrat(offresPeriode);
        List<TopOffreDto> topOffres = construireTopOffres(candidaturesPeriode, offresParId, entreprisesParId);
        List<TopRecruteurDto> topRecruteurs = construireTopRecruteurs(
                tousUtilisateurs, tousEntretiens, candidaturesPeriode, fromEff, toEff, entreprisesParId
        );
        List<FunnelEtapeDto> funnel = construireFunnel(candidaturesPeriode);
        List<ActivitePointDto> activitePlateforme = construireActivite(buckets, tousLogins, tousAuditLogs);
        List<RepartitionItemDto> topEntreprises = construireTopEntreprises(candidaturesPeriode, entreprisesParId);
        List<RepartitionItemDto> competencesTop = construireCompetencesTop(offresPeriode);
        List<InsightDto> insights = construireInsights(
                candidaturesPeriode, datesCandidaturesToutes, prevFrom, prevTo,
                toutesOffres, toutesCandidatures, competencesTop
        );

        StatisticsMetaDto meta = new StatisticsMetaDto();
        meta.setFrom(fromEff.toString());
        meta.setTo(toEff.toString());
        meta.setGenereLe(LocalDateTime.now().toString());
        meta.setAvertissements(construireAvertissements(tousLogins));

        StatisticsDashboardResponse reponse = new StatisticsDashboardResponse();
        reponse.setMeta(meta);
        reponse.setKpis(kpis);
        reponse.setEvolution(evolution);
        reponse.setRepartitionCandidatures(repartitionCandidatures);
        reponse.setRepartitionTypeContrat(repartitionTypeContrat);
        reponse.setTopOffres(topOffres);
        reponse.setTopRecruteurs(topRecruteurs);
        reponse.setFunnel(funnel);
        reponse.setActivitePlateforme(activitePlateforme);
        reponse.setTopEntreprises(topEntreprises);
        reponse.setCompetencesTop(competencesTop);
        reponse.setInsights(insights);
        return reponse;
    }

    // =========================== Dates & buckets ===========================

    private LocalDate dateCreationCandidat(Candidat candidat) {
        Utilisateur utilisateur = candidat.getUtilisateur();
        return (utilisateur != null && utilisateur.getDateCreation() != null)
                ? utilisateur.getDateCreation().toLocalDate()
                : null;
    }

    private LocalDate parseDate(String brute) {
        if (brute == null || brute.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(brute.length() >= 10 ? brute.substring(0, 10) : brute, DATE_SIMPLE);
        } catch (Exception exception) {
            return null;
        }
    }

    private long compterDansIntervalle(List<LocalDate> dates, LocalDate debut, LocalDate fin) {
        long compte = 0;
        for (LocalDate date : dates) {
            if (date != null && !date.isBefore(debut) && !date.isAfter(fin)) {
                compte++;
            }
        }
        return compte;
    }

    private double arrondir1(double valeur) {
        return Math.round(valeur * 10.0) / 10.0;
    }

    private static class Bucket {
        private final String label;
        private final LocalDate debut;
        private final LocalDate fin;
        private final String granularite;

        private Bucket(String label, LocalDate debut, LocalDate fin, String granularite) {
            this.label = label;
            this.debut = debut;
            this.fin = fin;
            this.granularite = granularite;
        }
    }

    /**
     * Découpe [from, to] en sous-périodes pour les sparklines des KPI, le
     * graphique d'évolution et le graphique d'activité de la plateforme :
     * un point par jour si la plage fait 31 jours ou moins, un point par
     * semaine glissante jusqu'à 180 jours, sinon un point par mois civil.
     */
    private List<Bucket> construireBuckets(LocalDate from, LocalDate to) {
        long jours = ChronoUnit.DAYS.between(from, to) + 1;
        List<Bucket> buckets = new ArrayList<>();

        if (jours <= 31) {
            for (LocalDate jour = from; !jour.isAfter(to); jour = jour.plusDays(1)) {
                buckets.add(new Bucket(jour.getDayOfMonth() + "/" + jour.getMonthValue(), jour, jour, "jour"));
            }
        } else if (jours <= 180) {
            LocalDate debut = from;
            while (!debut.isAfter(to)) {
                LocalDate fin = debut.plusDays(6).isAfter(to) ? to : debut.plusDays(6);
                buckets.add(new Bucket(debut.getDayOfMonth() + "/" + debut.getMonthValue(), debut, fin, "semaine"));
                debut = fin.plusDays(1);
            }
        } else {
            LocalDate debut = from;
            while (!debut.isAfter(to)) {
                LocalDate finMois = debut.withDayOfMonth(debut.lengthOfMonth());
                LocalDate fin = finMois.isAfter(to) ? to : finMois;
                buckets.add(new Bucket(NOMS_MOIS.get(fin.getMonthValue() - 1), debut, fin, "mois"));
                debut = fin.plusDays(1);
            }
        }

        return buckets;
    }

    // =========================== KPI & évolution ===========================

    private KpiDto construireKpi(
            List<LocalDate> dates, LocalDate from, LocalDate to, LocalDate prevFrom, LocalDate prevTo, List<Bucket> buckets
    ) {
        KpiDto dto = new KpiDto();
        long courant = compterDansIntervalle(dates, from, to);
        long precedent = compterDansIntervalle(dates, prevFrom, prevTo);

        dto.setValeur(courant);
        dto.setSparkline(buckets.stream().map(b -> (int) compterDansIntervalle(dates, b.debut, b.fin)).toList());

        if (precedent == 0) {
            dto.setVariationPct(null);
            dto.setTendance(courant > 0 ? "up" : "flat");
        } else {
            double variation = ((double) (courant - precedent) / precedent) * 100.0;
            dto.setVariationPct(arrondir1(variation));
            dto.setTendance(variation > 0 ? "up" : variation < 0 ? "down" : "flat");
        }

        return dto;
    }

    private EvolutionDto construireEvolution(
            List<Bucket> buckets, String granularite,
            List<LocalDate> datesCandidatures, List<LocalDate> datesEntretiens, List<LocalDate> datesEmbauches
    ) {
        List<EvolutionPointDto> points = new ArrayList<>();
        for (Bucket bucket : buckets) {
            EvolutionPointDto point = new EvolutionPointDto();
            point.setLabel(bucket.label);
            point.setDateIso(bucket.debut.toString());
            point.setCandidatures((int) compterDansIntervalle(datesCandidatures, bucket.debut, bucket.fin));
            point.setEntretiens((int) compterDansIntervalle(datesEntretiens, bucket.debut, bucket.fin));
            point.setEmbauches((int) compterDansIntervalle(datesEmbauches, bucket.debut, bucket.fin));
            points.add(point);
        }

        EvolutionDto evolution = new EvolutionDto();
        evolution.setGranularite(granularite);
        evolution.setPoints(points);
        return evolution;
    }

    // =========================== Répartitions ===========================

    private List<RepartitionItemDto> construireRepartitionStatuts(List<Candidature> candidatures) {
        long total = candidatures.size();
        List<RepartitionItemDto> items = new ArrayList<>();

        for (String statut : STATUTS_CANDIDATURE) {
            long n = candidatures.stream().filter(c -> statut.equalsIgnoreCase(c.getStatut())).count();
            RepartitionItemDto item = new RepartitionItemDto();
            item.setCle(statut);
            item.setLibelle(LABELS_STATUT.getOrDefault(statut, statut));
            item.setValeur(n);
            item.setPourcentage(total > 0 ? arrondir1((n * 100.0) / total) : 0);
            items.add(item);
        }

        return items;
    }

    /**
     * Remplace "Sources des candidatures" (LinkedIn/Indeed...) : le champ
     * `source` du modèle n'est jamais alimenté côté backend. Le type de
     * contrat des offres publiées sur la période est une donnée réelle et
     * disponible.
     */
    private List<RepartitionItemDto> construireRepartitionTypeContrat(List<Offre> offres) {
        long total = offres.size();
        Map<String, Long> comptes = new LinkedHashMap<>();

        for (Offre offre : offres) {
            String type = offre.getTypeContrat();
            String cle = (type == null || type.isBlank()) ? "Non précisé" : type;
            comptes.merge(cle, 1L, Long::sum);
        }

        return comptes.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(entry -> {
                    RepartitionItemDto item = new RepartitionItemDto();
                    item.setCle(entry.getKey());
                    item.setLibelle(entry.getKey());
                    item.setValeur(entry.getValue());
                    item.setPourcentage(total > 0 ? arrondir1((entry.getValue() * 100.0) / total) : 0);
                    return item;
                })
                .toList();
    }

    // =========================== Top offres / recruteurs ===========================

    private List<TopOffreDto> construireTopOffres(
            List<Candidature> candidaturesPeriode, Map<Long, Offre> offresParId, Map<Long, Entreprise> entreprisesParId
    ) {
        Map<Long, Long> comptesParOffre = candidaturesPeriode.stream()
                .filter(c -> c.getOffre() != null && c.getOffre().getId() != null)
                .collect(Collectors.groupingBy(c -> c.getOffre().getId(), Collectors.counting()));

        return comptesParOffre.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .map(entry -> {
                    Offre offre = offresParId.get(entry.getKey());
                    TopOffreDto dto = new TopOffreDto();
                    dto.setId(entry.getKey());
                    dto.setCandidatures(entry.getValue());
                    if (offre != null) {
                        dto.setTitre(offre.getTitre());
                        dto.setStatut(offre.getStatut());
                        Entreprise entreprise = offre.getEntrepriseId() != null
                                ? entreprisesParId.get(offre.getEntrepriseId())
                                : null;
                        if (entreprise != null) {
                            dto.setEntrepriseId(entreprise.getId());
                            dto.setEntrepriseNom(entreprise.getNom());
                        } else {
                            dto.setEntrepriseNom(offre.getEntreprise());
                        }
                    }
                    return dto;
                })
                .toList();
    }

    /**
     * Classement objectif (pas de score arbitraire) : somme des entretiens
     * organisés sur la période (Entretien.recruteurId) et des candidatures
     * traitées sur la période (Candidature.traiteParId).
     */
    private List<TopRecruteurDto> construireTopRecruteurs(
            List<Utilisateur> utilisateurs, List<Entretien> tousEntretiens, List<Candidature> candidaturesPeriode,
            LocalDate from, LocalDate to, Map<Long, Entreprise> entreprisesParId
    ) {
        Map<Long, Long> entretiensParRecruteur = tousEntretiens.stream()
                .filter(e -> e.getRecruteurId() != null)
                .filter(e -> {
                    LocalDate d = parseDate(e.getDateEntretien());
                    return d != null && !d.isBefore(from) && !d.isAfter(to);
                })
                .collect(Collectors.groupingBy(Entretien::getRecruteurId, Collectors.counting()));

        Map<Long, Long> candidaturesTraiteesParRecruteur = candidaturesPeriode.stream()
                .filter(c -> c.getTraiteParId() != null)
                .collect(Collectors.groupingBy(Candidature::getTraiteParId, Collectors.counting()));

        List<TopRecruteurDto> resultats = new ArrayList<>();

        for (Utilisateur utilisateur : utilisateurs) {
            if (utilisateur.getRole() != Role.RECRUTEUR) {
                continue;
            }

            long entretiens = entretiensParRecruteur.getOrDefault(utilisateur.getId(), 0L);
            long traitees = candidaturesTraiteesParRecruteur.getOrDefault(utilisateur.getId(), 0L);
            long total = entretiens + traitees;

            if (total == 0) {
                continue;
            }

            TopRecruteurDto dto = new TopRecruteurDto();
            dto.setId(utilisateur.getId());
            dto.setNom((blank(utilisateur.getPrenom()) + " " + blank(utilisateur.getNom())).trim());
            dto.setInitiales(initiales(utilisateur));
            dto.setEntretiensOrganises(entretiens);
            dto.setCandidaturesTraitees(traitees);
            dto.setTotal(total);

            if (utilisateur.getEntrepriseId() != null) {
                Entreprise entreprise = entreprisesParId.get(utilisateur.getEntrepriseId());
                if (entreprise != null) {
                    dto.setEntrepriseId(entreprise.getId());
                    dto.setEntrepriseNom(entreprise.getNom());
                }
            }

            resultats.add(dto);
        }

        return resultats.stream()
                .sorted(Comparator.comparingLong(TopRecruteurDto::getTotal).reversed())
                .limit(5)
                .toList();
    }

    private String blank(String valeur) {
        return valeur == null ? "" : valeur;
    }

    private String initiales(Utilisateur utilisateur) {
        String prenom = utilisateur.getPrenom();
        String nom = utilisateur.getNom();
        String initPrenom = prenom != null && !prenom.isBlank() ? prenom.substring(0, 1).toUpperCase() : "";
        String initNom = nom != null && !nom.isBlank() ? nom.substring(0, 1).toUpperCase() : "";
        String resultat = initPrenom + initNom;
        return resultat.isBlank() ? "?" : resultat;
    }

    // =========================== Funnel ===========================

    /**
     * Entonnoir honnête compte tenu de l'absence d'historique de statut :
     * chaque étape ne compte que les candidatures dont le statut ACTUEL a
     * dépassé cette étape. Les candidatures REFUSEE sont exclues des étapes
     * intermédiaires car on ne sait pas jusqu'où elles étaient allées avant
     * le refus — les inclure fabriquerait une progression non observée.
     */
    private List<FunnelEtapeDto> construireFunnel(List<Candidature> candidaturesPeriode) {
        long total = candidaturesPeriode.size();
        long preselections = candidaturesPeriode.stream()
                .filter(c -> estStatut(c, "PRESELECTIONNEE", "ENTRETIEN", "ACCEPTEE"))
                .count();
        long entretiens = candidaturesPeriode.stream()
                .filter(c -> estStatut(c, "ENTRETIEN", "ACCEPTEE"))
                .count();
        long embauches = candidaturesPeriode.stream()
                .filter(c -> estStatut(c, "ACCEPTEE"))
                .count();

        List<FunnelEtapeDto> etapes = new ArrayList<>();
        etapes.add(construireEtapeFunnel("candidatures", "Candidatures", total, total, null));
        etapes.add(construireEtapeFunnel("preselections", "Présélections", preselections, total, (double) total));
        etapes.add(construireEtapeFunnel("entretiens", "Entretiens", entretiens, total, (double) preselections));
        etapes.add(construireEtapeFunnel("embauches", "Embauches", embauches, total, (double) entretiens));
        return etapes;
    }

    private boolean estStatut(Candidature candidature, String... statuts) {
        String statut = candidature.getStatut();
        if (statut == null) {
            return false;
        }
        for (String s : statuts) {
            if (s.equalsIgnoreCase(statut)) {
                return true;
            }
        }
        return false;
    }

    private FunnelEtapeDto construireEtapeFunnel(
            String cle, String libelle, long valeur, long total, Double etapePrecedenteValeur
    ) {
        FunnelEtapeDto dto = new FunnelEtapeDto();
        dto.setCle(cle);
        dto.setLibelle(libelle);
        dto.setValeur(valeur);
        dto.setPourcentageDuTotal(total > 0 ? arrondir1((valeur * 100.0) / total) : 0);
        if (etapePrecedenteValeur != null && etapePrecedenteValeur > 0) {
            dto.setPourcentageEtapePrecedente(arrondir1((valeur * 100.0) / etapePrecedenteValeur));
        } else {
            dto.setPourcentageEtapePrecedente(null);
        }
        return dto;
    }

    // =========================== Activité plateforme ===========================

    private List<ActivitePointDto> construireActivite(
            List<Bucket> buckets, List<LoginHistory> logins, List<AuditLog> auditLogs
    ) {
        List<LocalDate> datesConnexions = logins.stream()
                .filter(LoginHistory::isSucces)
                .map(LoginHistory::getDateConnexion)
                .filter(Objects::nonNull)
                .map(LocalDateTime::toLocalDate)
                .toList();

        List<LocalDate> datesActions = auditLogs.stream()
                .map(AuditLog::getDateAction)
                .filter(Objects::nonNull)
                .map(LocalDateTime::toLocalDate)
                .toList();

        List<ActivitePointDto> points = new ArrayList<>();
        for (Bucket bucket : buckets) {
            ActivitePointDto point = new ActivitePointDto();
            point.setLabel(bucket.label);
            point.setConnexions((int) compterDansIntervalle(datesConnexions, bucket.debut, bucket.fin));
            point.setActions((int) compterDansIntervalle(datesActions, bucket.debut, bucket.fin));
            points.add(point);
        }
        return points;
    }

    // =========================== Entreprises & compétences ===========================

    private List<RepartitionItemDto> construireTopEntreprises(
            List<Candidature> candidaturesPeriode, Map<Long, Entreprise> entreprisesParId
    ) {
        Map<Long, Long> comptes = candidaturesPeriode.stream()
                .filter(c -> c.getOffre() != null && c.getOffre().getEntrepriseId() != null)
                .collect(Collectors.groupingBy(c -> c.getOffre().getEntrepriseId(), Collectors.counting()));

        long total = comptes.values().stream().mapToLong(Long::longValue).sum();

        return comptes.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .map(entry -> {
                    Entreprise entreprise = entreprisesParId.get(entry.getKey());
                    RepartitionItemDto item = new RepartitionItemDto();
                    item.setId(entry.getKey());
                    item.setCle(String.valueOf(entry.getKey()));
                    item.setLibelle(entreprise != null ? entreprise.getNom() : ("Entreprise #" + entry.getKey()));
                    item.setValeur(entry.getValue());
                    item.setPourcentage(total > 0 ? arrondir1((entry.getValue() * 100.0) / total) : 0);
                    return item;
                })
                .toList();
    }

    private List<String> lireListe(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (JsonProcessingException exception) {
            return List.of();
        }
    }

    /**
     * Remplace la carte géographique de la maquette : Candidat ne porte
     * aucun champ pays/ville/localisation. Les compétences obligatoires
     * réellement déclarées sur les offres publiées pendant la période sont
     * une donnée disponible et pertinente pour un dashboard de recrutement.
     */
    private List<RepartitionItemDto> construireCompetencesTop(List<Offre> offresPeriode) {
        Map<String, Long> comptes = new LinkedHashMap<>();
        for (Offre offre : offresPeriode) {
            for (String competence : lireListe(offre.getCompetencesObligatoiresJson())) {
                if (competence == null || competence.isBlank()) {
                    continue;
                }
                comptes.merge(competence.trim(), 1L, Long::sum);
            }
        }

        long total = comptes.values().stream().mapToLong(Long::longValue).sum();

        return comptes.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(8)
                .map(entry -> {
                    RepartitionItemDto item = new RepartitionItemDto();
                    item.setCle(entry.getKey());
                    item.setLibelle(entry.getKey());
                    item.setValeur(entry.getValue());
                    item.setPourcentage(total > 0 ? arrondir1((entry.getValue() * 100.0) / total) : 0);
                    return item;
                })
                .toList();
    }

    // =========================== Insights IA ===========================

    /**
     * Chaque insight n'est ajouté que si la règle qui le déclenche est
     * réellement vérifiée sur les données ; le texte ne fait que mettre en
     * mots des chiffres déjà calculés ci-dessus — aucun LLM n'intervient
     * dans le calcul.
     */
    private List<InsightDto> construireInsights(
            List<Candidature> candidaturesPeriode, List<LocalDate> datesCandidaturesToutes,
            LocalDate prevFrom, LocalDate prevTo,
            List<Offre> toutesOffres, List<Candidature> toutesCandidatures, List<RepartitionItemDto> competencesTop
    ) {
        List<InsightDto> insights = new ArrayList<>();

        long courant = candidaturesPeriode.size();
        long precedent = compterDansIntervalle(datesCandidaturesToutes, prevFrom, prevTo);
        if (precedent > 0) {
            double variation = ((double) (courant - precedent) / precedent) * 100.0;
            if (Math.abs(variation) >= 5.0) {
                InsightDto insight = new InsightDto();
                insight.setType("CROISSANCE_CANDIDATURES");
                insight.setIcone(variation > 0 ? "tendance-hausse" : "tendance-baisse");
                insight.setNiveau(variation > 0 ? "INFO" : "ATTENTION");
                insight.setTitre(variation > 0 ? "Candidatures en hausse" : "Candidatures en baisse");
                insight.setTexte(
                        "Le nombre de candidatures a " + (variation > 0 ? "augmenté" : "diminué") + " de "
                                + Math.abs(Math.round(variation)) + "% par rapport à la période précédente ("
                                + precedent + " → " + courant + ")."
                );
                insights.add(insight);
            }
        }

        LocalDate seuilStagnation = LocalDate.now().minusDays(15);
        Map<Long, Long> candidaturesParOffre = toutesCandidatures.stream()
                .filter(c -> c.getOffre() != null && c.getOffre().getId() != null)
                .collect(Collectors.groupingBy(c -> c.getOffre().getId(), Collectors.counting()));

        long offresSansCandidature = toutesOffres.stream()
                .filter(o -> "ACTIVE".equalsIgnoreCase(o.getStatut()))
                .filter(o -> {
                    LocalDate publication = parseDate(o.getDatePublication());
                    return publication != null && publication.isBefore(seuilStagnation);
                })
                .filter(o -> candidaturesParOffre.getOrDefault(o.getId(), 0L) == 0L)
                .count();

        if (offresSansCandidature > 0) {
            InsightDto insight = new InsightDto();
            insight.setType("OFFRES_SANS_CANDIDATURE");
            insight.setIcone("dossier-alerte");
            insight.setNiveau("ATTENTION");
            insight.setTitre("Offres sans candidature");
            insight.setTexte(
                    offresSansCandidature + " offre" + (offresSansCandidature > 1 ? "s" : "") + " active"
                            + (offresSansCandidature > 1 ? "s" : "") + " n'a" + (offresSansCandidature > 1 ? "nt" : "")
                            + " reçu aucune candidature depuis plus de 15 jours."
            );
            insights.add(insight);
        }

        long entretiensPeriode = candidaturesPeriode.stream().filter(c -> estStatut(c, "ENTRETIEN", "ACCEPTEE")).count();
        long embauchesPeriode = candidaturesPeriode.stream().filter(c -> estStatut(c, "ACCEPTEE")).count();
        if (entretiensPeriode > 0) {
            double taux = (embauchesPeriode * 100.0) / entretiensPeriode;
            InsightDto insight = new InsightDto();
            insight.setType("CONVERSION_ENTRETIEN_EMBAUCHE");
            insight.setIcone("cible");
            insight.setNiveau("INFO");
            insight.setTitre("Conversion entretien → embauche");
            insight.setTexte(
                    Math.round(taux) + "% des candidatures ayant atteint l'étape entretien sur la période ont été acceptées ("
                            + embauchesPeriode + " sur " + entretiensPeriode + ")."
            );
            insights.add(insight);
        }

        if (!competencesTop.isEmpty()) {
            RepartitionItemDto premiere = competencesTop.get(0);
            InsightDto insight = new InsightDto();
            insight.setType("COMPETENCE_PLUS_DEMANDEE");
            insight.setIcone("etoile");
            insight.setNiveau("INFO");
            insight.setTitre("Compétence la plus demandée");
            insight.setTexte(
                    "\"" + premiere.getLibelle() + "\" est la compétence obligatoire la plus fréquente parmi les offres publiées sur la période ("
                            + Math.round(premiere.getPourcentage()) + "% des mentions)."
            );
            insights.add(insight);
        }

        return insights;
    }

    private List<String> construireAvertissements(List<LoginHistory> logins) {
        List<String> avertissements = new ArrayList<>();
        if (logins.isEmpty()) {
            avertissements.add(
                    "L'historique des connexions vient d'être mis en place : l'activité de la plateforme peut apparaître sous-estimée sur les périodes anciennes."
            );
        }
        avertissements.add(
                "\"Embauches\" est calculé à partir des candidatures au statut \"Acceptée\", regroupées par leur date de candidature (le modèle de données ne conserve pas de date de décision distincte)."
        );
        return avertissements;
    }
}
