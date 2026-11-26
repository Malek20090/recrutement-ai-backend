package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.CandidatStatistiquesDtos.ActiviteDto;
import com.stage.recrutementaibackend.dto.CandidatStatistiquesDtos.CandidatDashboardResponse;
import com.stage.recrutementaibackend.dto.CandidatStatistiquesDtos.CandidatKpisDto;
import com.stage.recrutementaibackend.dto.CandidatStatistiquesDtos.EvolutionPointDto;
import com.stage.recrutementaibackend.dto.CandidatStatistiquesDtos.RepartitionStatutDto;
import com.stage.recrutementaibackend.dto.CandidatStatistiquesDtos.TopEntrepriseDto;
import com.stage.recrutementaibackend.dto.OffreDtos.MatchResultDto;
import com.stage.recrutementaibackend.entity.AlerteEmploi;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.entity.SignalementProbleme;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.AlerteEmploiRepository;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.OffreRepository;
import com.stage.recrutementaibackend.repository.SignalementProblemeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Alimente les pages candidat "Statistiques" et "Tableaux de bord" (un seul
 * endpoint consolidé, comme le tableau de bord Admin > Statistiques). Tout
 * est calculé à partir des données réellement enregistrées pour le candidat
 * connecté — aucune valeur fictive. Le score de compatibilité moyen réutilise
 * MatchingService (algorithme déterministe, sans appel externe) via
 * OffreService#calculerMatch ; une candidature dont l'offre a été supprimée
 * ou dont le calcul échoue est simplement exclue de la moyenne plutôt que de
 * faire échouer tout le tableau de bord.
 */
@Service
public class CandidatStatistiquesService {

    private static final List<String> ORDRE_STATUTS = List.of(
            "NOUVELLE", "PRESELECTIONNEE", "ENTRETIEN", "ACCEPTEE", "REFUSEE"
    );

    private static final Map<String, String> LIBELLES_STATUTS = Map.of(
            "NOUVELLE", "Nouvelle",
            "PRESELECTIONNEE", "Présélectionnée",
            "ENTRETIEN", "Entretien",
            "ACCEPTEE", "Acceptée",
            "REFUSEE", "Refusée"
    );

    private static final int MOIS_EVOLUTION = 6;
    private static final int TOP_ENTREPRISES_LIMITE = 5;
    private static final int ACTIVITE_LIMITE = 8;

    private final CandidatureRepository candidatureRepository;
    private final CandidatRepository candidatRepository;
    private final AlerteEmploiRepository alerteEmploiRepository;
    private final SignalementProblemeRepository signalementProblemeRepository;
    private final OffreRepository offreRepository;
    private final OffreService offreService;

    public CandidatStatistiquesService(
            CandidatureRepository candidatureRepository,
            CandidatRepository candidatRepository,
            AlerteEmploiRepository alerteEmploiRepository,
            SignalementProblemeRepository signalementProblemeRepository,
            OffreRepository offreRepository,
            OffreService offreService
    ) {
        this.candidatureRepository = candidatureRepository;
        this.candidatRepository = candidatRepository;
        this.alerteEmploiRepository = alerteEmploiRepository;
        this.signalementProblemeRepository = signalementProblemeRepository;
        this.offreRepository = offreRepository;
        this.offreService = offreService;
    }

    @Transactional(readOnly = true)
    public CandidatDashboardResponse getDashboard(Authentication authentication) {
        Long utilisateurId = Long.parseLong(authentication.getName());
        Candidat candidat = candidatRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "CANDIDAT_INTROUVABLE",
                        "Profil candidat introuvable pour cet utilisateur."
                ));

        List<Candidature> candidatures = candidatureRepository.findByCandidatId(candidat.getId());
        List<AlerteEmploi> alertes = alerteEmploiRepository.findByCandidatIdOrderByDateCreationDesc(candidat.getId());
        List<SignalementProbleme> signalements =
                signalementProblemeRepository.findByUtilisateurIdOrderByDateCreationDesc(utilisateurId);

        CandidatDashboardResponse reponse = new CandidatDashboardResponse();
        reponse.setKpis(construireKpis(candidatures, utilisateurId));
        reponse.setRepartitionParStatut(construireRepartition(candidatures));
        reponse.setEvolution(construireEvolution(candidatures));
        reponse.setTopEntreprises(construireTopEntreprises(candidatures));
        reponse.setActiviteRecente(construireActivite(candidatures, alertes, signalements));
        reponse.setAlertesActives(alertes.size());
        reponse.setSignalementsEnCours(
                signalements.stream().filter(s -> !"RESOLU".equalsIgnoreCase(s.getStatut())).count()
        );
        reponse.setOffresDisponibles(
                offreRepository.findAll().stream()
                        .filter(offre -> "ACTIVE".equalsIgnoreCase(offre.getStatut()))
                        .count()
        );

        return reponse;
    }

    private CandidatKpisDto construireKpis(List<Candidature> candidatures, Long utilisateurId) {
        CandidatKpisDto kpis = new CandidatKpisDto();
        long total = candidatures.size();

        long enCours = candidatures.stream()
                .filter(c -> !estStatut(c, "ACCEPTEE") && !estStatut(c, "REFUSEE"))
                .count();

        long entretiensObtenus = candidatures.stream()
                .filter(c -> estStatut(c, "ENTRETIEN") || estStatut(c, "ACCEPTEE"))
                .count();

        long reponses = candidatures.stream()
                .filter(c -> !estStatut(c, "NOUVELLE"))
                .count();

        kpis.setTotalCandidatures(total);
        kpis.setCandidaturesEnCours(enCours);
        kpis.setEntretiensObtenus(entretiensObtenus);
        kpis.setTauxReponse(total > 0 ? Math.round(reponses * 1000.0 / total) / 10.0 : 0.0);
        kpis.setScoreMoyen(scoreMoyen(candidatures, utilisateurId));

        return kpis;
    }

    private Integer scoreMoyen(List<Candidature> candidatures, Long utilisateurId) {
        List<Integer> scores = new ArrayList<>();

        for (Candidature candidature : candidatures) {
            if (candidature.getOffre() == null || candidature.getOffre().getId() == null) {
                continue;
            }
            try {
                MatchResultDto match = offreService.calculerMatch(utilisateurId, candidature.getOffre().getId());
                if (match != null) {
                    scores.add(match.getScore());
                }
            } catch (Exception ignoree) {
                // Offre supprimée ou calcul impossible : cette candidature est
                // simplement exclue de la moyenne plutôt que de faire échouer
                // tout le tableau de bord.
            }
        }

        if (scores.isEmpty()) {
            return null;
        }

        return (int) Math.round(scores.stream().mapToInt(Integer::intValue).average().orElse(0));
    }

    private List<RepartitionStatutDto> construireRepartition(List<Candidature> candidatures) {
        long total = candidatures.size();
        Map<String, Long> parStatut = new LinkedHashMap<>();
        ORDRE_STATUTS.forEach(statut -> parStatut.put(statut, 0L));

        for (Candidature candidature : candidatures) {
            String statut = normaliserStatut(candidature.getStatut());
            parStatut.merge(statut, 1L, Long::sum);
        }

        List<RepartitionStatutDto> repartition = new ArrayList<>();
        for (String statut : ORDRE_STATUTS) {
            long valeur = parStatut.getOrDefault(statut, 0L);
            RepartitionStatutDto item = new RepartitionStatutDto();
            item.setCle(statut);
            item.setLibelle(LIBELLES_STATUTS.getOrDefault(statut, statut));
            item.setValeur(valeur);
            item.setPourcentage(total > 0 ? Math.round(valeur * 1000.0 / total) / 10.0 : 0.0);
            repartition.add(item);
        }

        return repartition;
    }

    private List<EvolutionPointDto> construireEvolution(List<Candidature> candidatures) {
        Map<YearMonth, Long> parMois = new LinkedHashMap<>();
        YearMonth moisCourant = YearMonth.now();

        for (int i = MOIS_EVOLUTION - 1; i >= 0; i--) {
            parMois.put(moisCourant.minusMonths(i), 0L);
        }

        for (Candidature candidature : candidatures) {
            LocalDate date = parserDate(candidature.getDateCandidature());
            if (date == null) {
                continue;
            }
            YearMonth mois = YearMonth.from(date);
            if (parMois.containsKey(mois)) {
                parMois.merge(mois, 1L, Long::sum);
            }
        }

        List<EvolutionPointDto> evolution = new ArrayList<>();
        parMois.forEach((mois, valeur) -> {
            EvolutionPointDto point = new EvolutionPointDto();
            String libelleMois = mois.getMonth().getDisplayName(TextStyle.SHORT, Locale.FRENCH);
            point.setLabel(capitaliser(libelleMois) + " " + mois.getYear());
            point.setDateIso(mois.toString());
            point.setCandidatures(valeur);
            evolution.add(point);
        });

        return evolution;
    }

    private List<TopEntrepriseDto> construireTopEntreprises(List<Candidature> candidatures) {
        Map<String, Long> parEntreprise = new LinkedHashMap<>();

        for (Candidature candidature : candidatures) {
            if (candidature.getOffre() == null) {
                continue;
            }
            String entreprise = candidature.getOffre().getEntreprise();
            if (entreprise == null || entreprise.isBlank()) {
                continue;
            }
            parEntreprise.merge(entreprise.trim(), 1L, Long::sum);
        }

        return parEntreprise.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(TOP_ENTREPRISES_LIMITE)
                .map(entry -> {
                    TopEntrepriseDto dto = new TopEntrepriseDto();
                    dto.setNom(entry.getKey());
                    dto.setCandidatures(entry.getValue());
                    return dto;
                })
                .toList();
    }

    private List<ActiviteDto> construireActivite(
            List<Candidature> candidatures,
            List<AlerteEmploi> alertes,
            List<SignalementProbleme> signalements
    ) {
        List<ActiviteDto> activites = new ArrayList<>();

        for (Candidature candidature : candidatures) {
            LocalDate date = parserDate(candidature.getDateCandidature());
            if (date == null) {
                continue;
            }
            ActiviteDto activite = new ActiviteDto();
            activite.setType("CANDIDATURE");
            String titreOffre = candidature.getOffre() != null ? candidature.getOffre().getTitre() : "une offre";
            activite.setTexte("Candidature envoyée pour « " + titreOffre + " »");
            activite.setDateIso(date.atStartOfDay().toString());
            activites.add(activite);
        }

        for (AlerteEmploi alerte : alertes) {
            if (alerte.getDateCreation() == null) {
                continue;
            }
            ActiviteDto activite = new ActiviteDto();
            activite.setType("ALERTE");
            activite.setTexte("Alerte emploi créée" + (alerte.getMotCle() != null ? " (" + alerte.getMotCle() + ")" : ""));
            activite.setDateIso(alerte.getDateCreation().toString());
            activites.add(activite);
        }

        for (SignalementProbleme signalement : signalements) {
            if (signalement.getDateCreation() == null) {
                continue;
            }
            ActiviteDto activite = new ActiviteDto();
            activite.setType("SIGNALEMENT");
            activite.setTexte("Signalement envoyé : « " + signalement.getSujet() + " »");
            activite.setDateIso(signalement.getDateCreation().toString());
            activites.add(activite);
        }

        return activites.stream()
                .sorted(Comparator.comparing(ActiviteDto::getDateIso).reversed())
                .limit(ACTIVITE_LIMITE)
                .toList();
    }

    private boolean estStatut(Candidature candidature, String statut) {
        return statut.equalsIgnoreCase(normaliserStatut(candidature.getStatut()));
    }

    private String normaliserStatut(String statut) {
        if (statut == null || statut.isBlank()) {
            return "NOUVELLE";
        }
        String normalise = statut.trim().toUpperCase(Locale.FRENCH);
        return ORDRE_STATUTS.contains(normalise) ? normalise : "NOUVELLE";
    }

    private LocalDate parserDate(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valeur.trim());
        } catch (Exception exception) {
            return null;
        }
    }

    private String capitaliser(String valeur) {
        if (valeur == null || valeur.isEmpty()) {
            return valeur;
        }
        return valeur.substring(0, 1).toUpperCase(Locale.FRENCH) + valeur.substring(1);
    }
}
