package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.AdminInsightsDtos.RecruiterRankingEntryDto;
import com.stage.recrutementaibackend.dto.AdminInsightsDtos.RecruiterRankingResponse;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.entity.Entreprise;
import com.stage.recrutementaibackend.entity.Entretien;
import com.stage.recrutementaibackend.entity.Role;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.EntrepriseRepository;
import com.stage.recrutementaibackend.repository.EntretienRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Classement des recruteurs (Top 5) de la page Admin > Recruteurs.
 *
 * Contrainte explicite : le calcul doit être déterministe côté backend,
 * jamais produit arbitrairement par un LLM. Le score est une formule fixe et
 * documentée ci-dessous ; ses composantes sont exposées dans `details` pour
 * que l'admin puisse voir exactement d'où vient le chiffre.
 *
 * Limite du modèle de données : ni Candidature ni Offre ne portent
 * d'attribution "recruteur propriétaire". Le seul signal réellement
 * attribuable à un recruteur précis est Entretien.recruteurId — le score est
 * donc bâti sur les entretiens qu'il a organisés, complété par
 * Candidature.traiteParId (nouvelle colonne additive, alimentée seulement à
 * partir de maintenant) quand disponible.
 */
@Service
public class RecruiterRankingService {

    private static final DateTimeFormatter DATE_ENTRETIEN = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Map<String, Integer> JOURS_PAR_PERIODE = Map.of(
            "7j", 7,
            "30d", 30,
            "3mois", 90,
            "6mois", 180
    );

    private final UtilisateurRepository utilisateurRepository;
    private final EntretienRepository entretienRepository;
    private final CandidatureRepository candidatureRepository;
    private final EntrepriseRepository entrepriseRepository;

    public RecruiterRankingService(
            UtilisateurRepository utilisateurRepository,
            EntretienRepository entretienRepository,
            CandidatureRepository candidatureRepository,
            EntrepriseRepository entrepriseRepository
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.entretienRepository = entretienRepository;
        this.candidatureRepository = candidatureRepository;
        this.entrepriseRepository = entrepriseRepository;
    }

    public RecruiterRankingResponse classer(String periode) {
        String periodeNormalisee = JOURS_PAR_PERIODE.containsKey(periode) ? periode : "30d";
        int jours = JOURS_PAR_PERIODE.get(periodeNormalisee);

        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime debutPeriode = maintenant.minusDays(jours);
        LocalDateTime debutPeriodePrecedente = maintenant.minusDays((long) jours * 2);

        List<Utilisateur> recruteurs = utilisateurRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.RECRUTEUR)
                .toList();

        List<Entretien> tousEntretiens = entretienRepository.findAll();
        Map<Long, List<Entretien>> entretiensParRecruteur = new HashMap<>();
        for (Entretien e : tousEntretiens) {
            if (e.getRecruteurId() != null) {
                entretiensParRecruteur.computeIfAbsent(e.getRecruteurId(), id -> new ArrayList<>()).add(e);
            }
        }

        Map<Long, Long> candidaturesTraiteesParRecruteur = candidatureRepository.findAll().stream()
                .filter(c -> c.getTraiteParId() != null)
                .collect(java.util.stream.Collectors.groupingBy(Candidature::getTraiteParId, java.util.stream.Collectors.counting()));

        Map<Long, Entreprise> entreprisesParId = new HashMap<>();

        List<RecruiterRankingEntryDto> entrees = new ArrayList<>();
        for (Utilisateur recruteur : recruteurs) {
            List<Entretien> siens = entretiensParRecruteur.getOrDefault(recruteur.getId(), List.of());

            ScoreCalcule courant = calculerScore(siens, debutPeriode, maintenant);
            ScoreCalcule precedent = calculerScore(siens, debutPeriodePrecedente, debutPeriode);

            long candidaturesTraitees = candidaturesTraiteesParRecruteur.getOrDefault(recruteur.getId(), 0L);

            Entreprise entreprise = recruteur.getEntrepriseId() == null
                    ? null
                    : entreprisesParId.computeIfAbsent(
                            recruteur.getEntrepriseId(), id -> entrepriseRepository.findById(id).orElse(null)
                    );

            RecruiterRankingEntryDto entree = new RecruiterRankingEntryDto();
            entree.setRecruteurId(recruteur.getId());
            entree.setNom((blank(recruteur.getPrenom()) + " " + blank(recruteur.getNom())).trim());
            entree.setInitiales(initiales(recruteur));
            if (entreprise != null) {
                entree.setEntrepriseId(entreprise.getId());
                entree.setEntrepriseNom(entreprise.getNom());
            }
            entree.setScore(courant.score);

            if (precedent.nbEntretiens > 0) {
                double evolution = ((courant.score - precedent.score) / Math.max(precedent.score, 1.0)) * 100.0;
                entree.setEvolutionPourcent(Math.round(evolution * 10.0) / 10.0);
            } else {
                entree.setEvolutionPourcent(null);
            }

            Map<String, Object> details = new HashMap<>();
            details.put("entretiensOrganises", courant.nbEntretiens);
            details.put("entretiensAvecDecision", courant.nbAvecDecision);
            details.put("tauxDecision", Math.round(courant.tauxDecision * 1000.0) / 10.0);
            details.put("delaiMoyenJours", courant.delaiMoyenJours);
            details.put("candidaturesTraitees", candidaturesTraitees);
            entree.setDetails(details);

            entrees.add(entree);
        }

        entrees.sort(Comparator.comparingDouble(RecruiterRankingEntryDto::getScore).reversed());

        List<RecruiterRankingEntryDto> top5 = entrees.stream().limit(5).toList();
        for (int i = 0; i < top5.size(); i++) {
            top5.get(i).setRang(i + 1);
        }

        return new RecruiterRankingResponse(periodeNormalisee, top5);
    }

    /**
     * Formule déterministe et documentée :
     *  - 10 points par entretien organisé sur la période (plafonné à 40) ;
     *  - jusqu'à 40 points selon le taux d'entretiens ayant reçu une décision
     *    (TERMINE ou ANNULE, par opposition à rester bloqué "À venir") ;
     *  - jusqu'à 20 points de bonus, dégressifs, selon la rapidité moyenne de
     *    prise en charge (délai entre la candidature et l'entretien) ;
     *  score final plafonné à 100, plancher à 0.
     */
    private ScoreCalcule calculerScore(List<Entretien> tousLesSiens, LocalDateTime debut, LocalDateTime fin) {
        List<Entretien> periode = tousLesSiens.stream()
                .filter(e -> e.getCreatedAt() != null && !e.getCreatedAt().isBefore(debut) && e.getCreatedAt().isBefore(fin))
                .toList();

        int nbEntretiens = periode.size();
        long nbAvecDecision = periode.stream()
                .filter(e -> "TERMINE".equalsIgnoreCase(e.getStatut()) || "ANNULE".equalsIgnoreCase(e.getStatut()))
                .count();
        double tauxDecision = nbEntretiens == 0 ? 0.0 : (double) nbAvecDecision / nbEntretiens;

        List<Long> delais = periode.stream()
                .map(this::delaiEnJours)
                .filter(Objects::nonNull)
                .toList();
        Double delaiMoyen = delais.isEmpty()
                ? null
                : delais.stream().mapToLong(Long::longValue).average().orElse(0);

        double pointsVolume = Math.min(40.0, nbEntretiens * 10.0);
        double pointsDecision = tauxDecision * 40.0;
        double pointsDelai = delaiMoyen == null ? 0.0 : Math.max(0.0, 20.0 - delaiMoyen);

        double score = Math.max(0.0, Math.min(100.0, pointsVolume + pointsDecision + pointsDelai));

        ScoreCalcule resultat = new ScoreCalcule();
        resultat.score = Math.round(score * 10.0) / 10.0;
        resultat.nbEntretiens = nbEntretiens;
        resultat.nbAvecDecision = nbAvecDecision;
        resultat.tauxDecision = tauxDecision;
        resultat.delaiMoyenJours = delaiMoyen == null ? null : Math.round(delaiMoyen * 10.0) / 10.0;
        return resultat;
    }

    private Long delaiEnJours(Entretien entretien) {
        if (entretien.getCandidature() == null || entretien.getCreatedAt() == null) {
            return null;
        }
        String dateCandidatureBrute = entretien.getCandidature().getDateCandidature();
        if (dateCandidatureBrute == null || dateCandidatureBrute.isBlank()) {
            return null;
        }
        try {
            LocalDate dateCandidature = LocalDate.parse(dateCandidatureBrute.substring(0, 10), DATE_ENTRETIEN);
            long jours = java.time.temporal.ChronoUnit.DAYS.between(dateCandidature, entretien.getCreatedAt().toLocalDate());
            return jours < 0 ? null : jours;
        } catch (Exception exception) {
            return null;
        }
    }

    private String initiales(Utilisateur utilisateur) {
        String prenom = utilisateur.getPrenom();
        String nom = utilisateur.getNom();
        String initPrenom = prenom != null && !prenom.isBlank() ? prenom.substring(0, 1).toUpperCase() : "";
        String initNom = nom != null && !nom.isBlank() ? nom.substring(0, 1).toUpperCase() : "";
        String resultat = initPrenom + initNom;
        return resultat.isBlank() ? "?" : resultat;
    }

    private String blank(String valeur) {
        return valeur == null ? "" : valeur;
    }

    private static class ScoreCalcule {
        double score;
        int nbEntretiens;
        long nbAvecDecision;
        double tauxDecision;
        Double delaiMoyenJours;
    }
}
