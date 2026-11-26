package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.AdminInsightsDtos.ActivityTrendPointDto;
import com.stage.recrutementaibackend.dto.AdminInsightsDtos.ActivityTrendResponse;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.entity.Entretien;
import com.stage.recrutementaibackend.entity.LoginHistory;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.EntretienRepository;
import com.stage.recrutementaibackend.repository.LoginHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Graphique "Activité des recruteurs" (carte pleine largeur en bas de la page
 * Admin > Recruteurs) : évolution réelle, dans le temps, des connexions, des
 * candidatures reçues, des entretiens organisés et des candidatures
 * désormais décidées.
 *
 * Contrainte explicite du projet : uniquement des données réellement
 * enregistrées, jamais de valeur inventée. Deux limites honnêtes du modèle de
 * données, déjà documentées ailleurs (voir Dashboard côté frontend et
 * Candidature côté backend) :
 *  - la table "login_history" vient d'être créée (migration V16) : les
 *    périodes antérieures à sa création afficheront donc 0 connexion — pas
 *    parce qu'il n'y en a pas eu, mais parce qu'elles n'étaient pas encore
 *    enregistrées ;
 *  - Candidature ne porte pas de date de décision distincte : la série
 *    "Décisions" compte les candidatures aujourd'hui ACCEPTEE/REFUSEE,
 *    regroupées par leur seule date connue (date de dépôt), pas par la date
 *    réelle à laquelle la décision a été prise.
 */
@Service
public class ActivityTrendService {

    private static final DateTimeFormatter DATE_SIMPLE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final List<String> NOMS_MOIS = List.of(
            "janv.", "févr.", "mars", "avr.", "mai", "juin",
            "juil.", "août", "sept.", "oct.", "nov.", "déc."
    );

    private final LoginHistoryRepository loginHistoryRepository;
    private final CandidatureRepository candidatureRepository;
    private final EntretienRepository entretienRepository;

    public ActivityTrendService(
            LoginHistoryRepository loginHistoryRepository,
            CandidatureRepository candidatureRepository,
            EntretienRepository entretienRepository
    ) {
        this.loginHistoryRepository = loginHistoryRepository;
        this.candidatureRepository = candidatureRepository;
        this.entretienRepository = entretienRepository;
    }

    public ActivityTrendResponse genererTendance(String periode) {
        String periodeNormalisee = ("30j".equals(periode) || "3mois".equals(periode) || "6mois".equals(periode))
                ? periode
                : "6mois";

        // Une seule requête, fenêtre la plus large possible (6 mois + marge) :
        // le filtrage par jour/mois se fait ensuite en mémoire.
        List<LoginHistory> connexions = loginHistoryRepository.findByDateConnexionAfter(
                LocalDateTime.now().minusMonths(6).minusDays(31)
        );
        List<Candidature> candidatures = candidatureRepository.findAll();
        List<Entretien> entretiens = entretienRepository.findAll();

        List<ActivityTrendPointDto> points = "30j".equals(periodeNormalisee)
                ? genererParJour(30, connexions, candidatures, entretiens)
                : genererParMois("3mois".equals(periodeNormalisee) ? 3 : 6, connexions, candidatures, entretiens);

        return new ActivityTrendResponse(periodeNormalisee, points);
    }

    private List<ActivityTrendPointDto> genererParJour(
            int nombreJours,
            List<LoginHistory> connexions,
            List<Candidature> candidatures,
            List<Entretien> entretiens
    ) {
        LocalDate aujourdHui = LocalDate.now();
        List<ActivityTrendPointDto> points = new ArrayList<>();

        for (int i = nombreJours - 1; i >= 0; i--) {
            LocalDate jour = aujourdHui.minusDays(i);

            ActivityTrendPointDto point = new ActivityTrendPointDto();
            point.setLabel(jour.getDayOfMonth() + "/" + jour.getMonthValue());
            point.setConnexions(compterConnexions(connexions, jour, jour));
            point.setCandidaturesRecues(compterCandidatures(candidatures, jour, jour, false));
            point.setEntretiens(compterEntretiens(entretiens, jour, jour));
            point.setDecisions(compterCandidatures(candidatures, jour, jour, true));

            points.add(point);
        }

        return points;
    }

    private List<ActivityTrendPointDto> genererParMois(
            int nombreMois,
            List<LoginHistory> connexions,
            List<Candidature> candidatures,
            List<Entretien> entretiens
    ) {
        LocalDate maintenant = LocalDate.now();
        List<ActivityTrendPointDto> points = new ArrayList<>();

        for (int i = nombreMois - 1; i >= 0; i--) {
            LocalDate premierJour = maintenant.minusMonths(i).withDayOfMonth(1);
            LocalDate dernierJour = premierJour.withDayOfMonth(premierJour.lengthOfMonth());

            ActivityTrendPointDto point = new ActivityTrendPointDto();
            point.setLabel(NOMS_MOIS.get(premierJour.getMonthValue() - 1));
            point.setConnexions(compterConnexions(connexions, premierJour, dernierJour));
            point.setCandidaturesRecues(compterCandidatures(candidatures, premierJour, dernierJour, false));
            point.setEntretiens(compterEntretiens(entretiens, premierJour, dernierJour));
            point.setDecisions(compterCandidatures(candidatures, premierJour, dernierJour, true));

            points.add(point);
        }

        return points;
    }

    private int compterConnexions(List<LoginHistory> connexions, LocalDate debut, LocalDate fin) {
        int compte = 0;
        for (LoginHistory connexion : connexions) {
            if (!connexion.isSucces() || connexion.getDateConnexion() == null) {
                continue;
            }
            LocalDate date = connexion.getDateConnexion().toLocalDate();
            if (!date.isBefore(debut) && !date.isAfter(fin)) {
                compte++;
            }
        }
        return compte;
    }

    private int compterCandidatures(
            List<Candidature> candidatures, LocalDate debut, LocalDate fin, boolean decideesSeulement
    ) {
        int compte = 0;
        for (Candidature candidature : candidatures) {
            LocalDate date = parserDate(candidature.getDateCandidature());
            if (date == null || date.isBefore(debut) || date.isAfter(fin)) {
                continue;
            }
            if (decideesSeulement) {
                String statut = candidature.getStatut();
                if (!"ACCEPTEE".equalsIgnoreCase(statut) && !"REFUSEE".equalsIgnoreCase(statut)) {
                    continue;
                }
            }
            compte++;
        }
        return compte;
    }

    private int compterEntretiens(List<Entretien> entretiens, LocalDate debut, LocalDate fin) {
        int compte = 0;
        for (Entretien entretien : entretiens) {
            LocalDate date = parserDate(entretien.getDateEntretien());
            if (date != null && !date.isBefore(debut) && !date.isAfter(fin)) {
                compte++;
            }
        }
        return compte;
    }

    private LocalDate parserDate(String brute) {
        if (brute == null || brute.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(brute.length() >= 10 ? brute.substring(0, 10) : brute, DATE_SIMPLE);
        } catch (Exception exception) {
            return null;
        }
    }
}
