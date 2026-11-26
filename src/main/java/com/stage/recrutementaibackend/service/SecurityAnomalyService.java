package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.AdminInsightsDtos.SecurityAnomalyDto;
import com.stage.recrutementaibackend.dto.AdminInsightsDtos.SecurityAnomaliesResponse;
import com.stage.recrutementaibackend.entity.AuditLog;
import com.stage.recrutementaibackend.entity.LoginHistory;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.repository.AuditLogRepository;
import com.stage.recrutementaibackend.repository.LoginHistoryRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Détection d'activité inhabituelle (page Admin > Recruteurs / Sécurité).
 *
 * Règles déterministes et explicables, basées sur LoginHistory et AuditLog.
 * Aucune géolocalisation précise n'est utilisée, et aucune donnée sensible
 * superflue n'est exposée : uniquement un libellé d'appareil générique
 * ("Chrome sur Windows") et des compteurs. Tous les seuils sont
 * configurables via application.properties.
 */
@Service
public class SecurityAnomalyService {

    private final LoginHistoryRepository loginHistoryRepository;
    private final AuditLogRepository auditLogRepository;
    private final UtilisateurRepository utilisateurRepository;

    private final long echecsConnexionSeuil;
    private final long echecsConnexionFenetreMinutes;
    private final int heureInhabituelleDebut;
    private final int heureInhabituelleFin;
    private final long volumeActionsSeuil;
    private final long volumeActionsFenetreHeures;
    private final long suppressionsSeuil;
    private final long fenetreAnalyseJours;

    public SecurityAnomalyService(
            LoginHistoryRepository loginHistoryRepository,
            AuditLogRepository auditLogRepository,
            UtilisateurRepository utilisateurRepository,
            @Value("${app.admin.anomalies.echecs-connexion-seuil}") long echecsConnexionSeuil,
            @Value("${app.admin.anomalies.echecs-connexion-fenetre-minutes}") long echecsConnexionFenetreMinutes,
            @Value("${app.admin.anomalies.heure-inhabituelle-debut}") int heureInhabituelleDebut,
            @Value("${app.admin.anomalies.heure-inhabituelle-fin}") int heureInhabituelleFin,
            @Value("${app.admin.anomalies.volume-actions-seuil}") long volumeActionsSeuil,
            @Value("${app.admin.anomalies.volume-actions-fenetre-heures}") long volumeActionsFenetreHeures,
            @Value("${app.admin.anomalies.suppressions-seuil}") long suppressionsSeuil,
            @Value("${app.admin.anomalies.fenetre-analyse-jours}") long fenetreAnalyseJours
    ) {
        this.loginHistoryRepository = loginHistoryRepository;
        this.auditLogRepository = auditLogRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.echecsConnexionSeuil = echecsConnexionSeuil;
        this.echecsConnexionFenetreMinutes = echecsConnexionFenetreMinutes;
        this.heureInhabituelleDebut = heureInhabituelleDebut;
        this.heureInhabituelleFin = heureInhabituelleFin;
        this.volumeActionsSeuil = volumeActionsSeuil;
        this.volumeActionsFenetreHeures = volumeActionsFenetreHeures;
        this.suppressionsSeuil = suppressionsSeuil;
        this.fenetreAnalyseJours = fenetreAnalyseJours;
    }

    public SecurityAnomaliesResponse detecter() {
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime debutFenetreAnalyse = maintenant.minusDays(fenetreAnalyseJours);

        List<LoginHistory> connexions = loginHistoryRepository.findByDateConnexionAfter(debutFenetreAnalyse);
        List<AuditLog> actions = auditLogRepository.findByDateActionAfter(debutFenetreAnalyse);

        List<SecurityAnomalyDto> anomalies = new ArrayList<>();
        anomalies.addAll(detecterNouveauxAppareils(connexions));
        anomalies.addAll(detecterEchecsConnexionRepetes(connexions, maintenant));
        anomalies.addAll(detecterVolumeActionsInhabituel(actions, maintenant));
        anomalies.addAll(detecterSuppressionsEnSerie(actions, maintenant));
        anomalies.addAll(detecterActiviteHeureInhabituelle(connexions, actions));

        anomalies.sort(
                Comparator.comparing((SecurityAnomalyDto a) -> niveauPoids(a.getNiveau())).reversed()
                        .thenComparing(SecurityAnomalyDto::getDate, Comparator.nullsLast(Comparator.reverseOrder()))
        );

        return new SecurityAnomaliesResponse(anomalies, maintenant.toString());
    }

    /**
     * Nouvel appareil : le libellé d'appareil de la dernière connexion
     * réussie d'un utilisateur n'apparaît dans aucune de ses connexions
     * réussies précédentes (sur la fenêtre d'analyse). Ne se déclenche que
     * s'il existe un historique antérieur (sinon il s'agit simplement de sa
     * toute première connexion, pas d'une anomalie).
     */
    private List<SecurityAnomalyDto> detecterNouveauxAppareils(List<LoginHistory> connexions) {
        Map<Long, List<LoginHistory>> parUtilisateur = connexions.stream()
                .filter(c -> c.isSucces() && c.getUtilisateurId() != null)
                .collect(Collectors.groupingBy(LoginHistory::getUtilisateurId));

        List<SecurityAnomalyDto> resultat = new ArrayList<>();
        for (Map.Entry<Long, List<LoginHistory>> entry : parUtilisateur.entrySet()) {
            List<LoginHistory> tries = entry.getValue().stream()
                    .sorted(Comparator.comparing(LoginHistory::getDateConnexion))
                    .toList();
            if (tries.size() < 2) {
                continue;
            }

            LoginHistory derniere = tries.get(tries.size() - 1);
            Set<String> appareilsPrecedents = new HashSet<>();
            for (int i = 0; i < tries.size() - 1; i++) {
                appareilsPrecedents.add(tries.get(i).getAppareil());
            }

            if (derniere.getAppareil() != null && !appareilsPrecedents.contains(derniere.getAppareil())) {
                resultat.add(construireAnomalie(
                        "NOUVEL_APPAREIL",
                        "ATTENTION",
                        entry.getKey(),
                        "Connexion depuis un nouvel appareil (" + derniere.getAppareil() + ")",
                        derniere.getDateConnexion(),
                        Map.of("appareil", derniere.getAppareil())
                ));
            }
        }
        return resultat;
    }

    private List<SecurityAnomalyDto> detecterEchecsConnexionRepetes(List<LoginHistory> connexions, LocalDateTime maintenant) {
        LocalDateTime debutFenetre = maintenant.minusMinutes(echecsConnexionFenetreMinutes);

        Map<String, List<LoginHistory>> parCible = connexions.stream()
                .filter(c -> !c.isSucces())
                .filter(c -> !c.getDateConnexion().isBefore(debutFenetre))
                .collect(Collectors.groupingBy(c ->
                        c.getUtilisateurId() != null ? "u:" + c.getUtilisateurId() : "e:" + c.getEmailTentative()
                ));

        List<SecurityAnomalyDto> resultat = new ArrayList<>();
        for (Map.Entry<String, List<LoginHistory>> entry : parCible.entrySet()) {
            List<LoginHistory> echecs = entry.getValue();
            if (echecs.size() < echecsConnexionSeuil) {
                continue;
            }
            LoginHistory dernier = echecs.stream().max(Comparator.comparing(LoginHistory::getDateConnexion)).orElseThrow();
            String niveau = echecs.size() >= echecsConnexionSeuil * 2 ? "CRITIQUE" : "IMPORTANT";
            resultat.add(construireAnomalie(
                    "ECHECS_CONNEXION_REPETES",
                    niveau,
                    dernier.getUtilisateurId(),
                    echecs.size() + " échecs de connexion en " + echecsConnexionFenetreMinutes + " minutes"
                            + (dernier.getUtilisateurId() == null ? " (" + dernier.getEmailTentative() + ")" : ""),
                    dernier.getDateConnexion(),
                    Map.of("nombreEchecs", echecs.size(), "fenetreMinutes", echecsConnexionFenetreMinutes)
            ));
        }
        return resultat;
    }

    private List<SecurityAnomalyDto> detecterVolumeActionsInhabituel(List<AuditLog> actions, LocalDateTime maintenant) {
        LocalDateTime debutFenetre = maintenant.minusHours(volumeActionsFenetreHeures);

        Map<Long, List<AuditLog>> parUtilisateur = actions.stream()
                .filter(a -> a.getUtilisateurId() != null)
                .filter(a -> !a.getDateAction().isBefore(debutFenetre))
                .collect(Collectors.groupingBy(AuditLog::getUtilisateurId));

        List<SecurityAnomalyDto> resultat = new ArrayList<>();
        for (Map.Entry<Long, List<AuditLog>> entry : parUtilisateur.entrySet()) {
            long total = entry.getValue().size();
            if (total < volumeActionsSeuil) {
                continue;
            }
            AuditLog dernier = entry.getValue().stream().max(Comparator.comparing(AuditLog::getDateAction)).orElseThrow();
            resultat.add(construireAnomalie(
                    "VOLUME_ACTIONS_INHABITUEL",
                    total >= volumeActionsSeuil * 2 ? "IMPORTANT" : "ATTENTION",
                    entry.getKey(),
                    total + " actions enregistrées en " + volumeActionsFenetreHeures + " heures",
                    dernier.getDateAction(),
                    Map.of("nombreActions", total, "fenetreHeures", volumeActionsFenetreHeures)
            ));
        }
        return resultat;
    }

    private List<SecurityAnomalyDto> detecterSuppressionsEnSerie(List<AuditLog> actions, LocalDateTime maintenant) {
        LocalDateTime debutFenetre = maintenant.minusHours(volumeActionsFenetreHeures);

        Map<Long, List<AuditLog>> suppressionsParUtilisateur = actions.stream()
                .filter(a -> a.getUtilisateurId() != null)
                .filter(a -> a.getAction() != null && a.getAction().contains("SUPPRIME"))
                .filter(a -> !a.getDateAction().isBefore(debutFenetre))
                .collect(Collectors.groupingBy(AuditLog::getUtilisateurId));

        List<SecurityAnomalyDto> resultat = new ArrayList<>();
        for (Map.Entry<Long, List<AuditLog>> entry : suppressionsParUtilisateur.entrySet()) {
            long total = entry.getValue().size();
            if (total < suppressionsSeuil) {
                continue;
            }
            AuditLog dernier = entry.getValue().stream().max(Comparator.comparing(AuditLog::getDateAction)).orElseThrow();
            resultat.add(construireAnomalie(
                    "SUPPRESSIONS_EN_SERIE",
                    total >= suppressionsSeuil * 2 ? "CRITIQUE" : "IMPORTANT",
                    entry.getKey(),
                    total + " suppressions en " + volumeActionsFenetreHeures + " heures",
                    dernier.getDateAction(),
                    Map.of("nombreSuppressions", total, "fenetreHeures", volumeActionsFenetreHeures)
            ));
        }
        return resultat;
    }

    /**
     * Connexions ou actions dont l'heure locale du serveur tombe dans la
     * plage configurée comme "inhabituelle" (par défaut 22h-6h). La plage
     * peut chevaucher minuit.
     */
    private List<SecurityAnomalyDto> detecterActiviteHeureInhabituelle(List<LoginHistory> connexions, List<AuditLog> actions) {
        Map<Long, Long> comptageParUtilisateur = new HashMap<>();
        Map<Long, LocalDateTime> derniereOccurrence = new HashMap<>();

        for (LoginHistory c : connexions) {
            if (c.isSucces() && c.getUtilisateurId() != null && estHeureInhabituelle(c.getDateConnexion())) {
                comptageParUtilisateur.merge(c.getUtilisateurId(), 1L, Long::sum);
                derniereOccurrence.merge(c.getUtilisateurId(), c.getDateConnexion(), (a, b) -> b.isAfter(a) ? b : a);
            }
        }
        for (AuditLog a : actions) {
            if (a.getUtilisateurId() != null && estHeureInhabituelle(a.getDateAction())) {
                comptageParUtilisateur.merge(a.getUtilisateurId(), 1L, Long::sum);
                derniereOccurrence.merge(a.getUtilisateurId(), a.getDateAction(), (x, y) -> y.isAfter(x) ? y : x);
            }
        }

        List<SecurityAnomalyDto> resultat = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : comptageParUtilisateur.entrySet()) {
            resultat.add(construireAnomalie(
                    "HEURE_INHABITUELLE",
                    "INFO",
                    entry.getKey(),
                    entry.getValue() + " action(s) entre " + heureInhabituelleDebut + "h et " + heureInhabituelleFin + "h",
                    derniereOccurrence.get(entry.getKey()),
                    Map.of("nombreOccurrences", entry.getValue())
            ));
        }
        return resultat;
    }

    private boolean estHeureInhabituelle(LocalDateTime date) {
        if (date == null) {
            return false;
        }
        int heure = date.getHour();
        if (heureInhabituelleDebut <= heureInhabituelleFin) {
            return heure >= heureInhabituelleDebut && heure < heureInhabituelleFin;
        }
        return heure >= heureInhabituelleDebut || heure < heureInhabituelleFin;
    }

    private SecurityAnomalyDto construireAnomalie(
            String type, String niveau, Long utilisateurId, String description, LocalDateTime date, Map<String, Object> donnees
    ) {
        SecurityAnomalyDto dto = new SecurityAnomalyDto();
        dto.setId(type + "_" + (utilisateurId != null ? utilisateurId : "inconnu") + "_" + date);
        dto.setType(type);
        dto.setNiveau(niveau);
        dto.setUtilisateurId(utilisateurId);
        if (utilisateurId != null) {
            utilisateurRepository.findById(utilisateurId).ifPresent(u ->
                    dto.setUtilisateurNom((blank(u.getPrenom()) + " " + blank(u.getNom())).trim())
            );
        }
        dto.setDescription(description);
        dto.setDate((date != null ? date : LocalDateTime.now()).toString());
        dto.setDonnees(donnees);
        return dto;
    }

    private String blank(String valeur) {
        return valeur == null ? "" : valeur;
    }

    private int niveauPoids(String niveau) {
        return switch (niveau == null ? "" : niveau) {
            case "CRITIQUE" -> 3;
            case "IMPORTANT" -> 2;
            case "ATTENTION" -> 1;
            default -> 0;
        };
    }
}
