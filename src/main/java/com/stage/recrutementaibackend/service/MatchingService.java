package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stage.recrutementaibackend.dto.CvDtos.CvProfilResponse;
import com.stage.recrutementaibackend.dto.CvDtos.ExperienceDto;
import com.stage.recrutementaibackend.dto.CvDtos.FormationDto;
import com.stage.recrutementaibackend.dto.OffreDtos.LangueRequiseDto;
import com.stage.recrutementaibackend.dto.OffreDtos.MatchResultDto;
import com.stage.recrutementaibackend.entity.Offre;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Score de compatibilité candidat / offre calculé de façon déterministe
 * (aucun appel à un modèle externe) à partir des données réelles du CV.
 */
@Service
public class MatchingService {

    private static final Map<String, Integer> RANG_NIVEAU_ETUDES = Map.ofEntries(
            Map.entry("Baccalauréat", 1),
            Map.entry("BTS/DUT", 2),
            Map.entry("Certification", 2),
            Map.entry("Autre", 2),
            Map.entry("Licence", 3),
            Map.entry("Master", 4),
            Map.entry("Ingénieur", 4),
            Map.entry("Doctorat", 5)
    );

    private static final Map<String, Integer> RANG_NIVEAU_LANGUE = Map.of(
            "A1", 1, "A2", 2, "B1", 3, "B2", 4, "C1", 5, "C2", 6, "Natif", 7
    );

    private final ObjectMapper objectMapper;

    public MatchingService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public MatchResultDto calculerMatch(CvProfilResponse cv, Offre offre) {
        List<String> competencesCandidat = new ArrayList<>();
        if (cv.getCompetences() != null) {
            cv.getCompetences().forEach(c -> {
                if (c.getNom() != null && !c.getNom().isBlank()) {
                    competencesCandidat.add(c.getNom());
                }
            });
        }
        if (cv.getCompetencesHumaines() != null) {
            competencesCandidat.addAll(cv.getCompetencesHumaines());
        }

        List<String> competencesRequises = new ArrayList<>();
        competencesRequises.addAll(lireListe(offre.getCompetencesObligatoiresJson()));
        competencesRequises.addAll(lireListe(offre.getCompetencesSouhaiteesJson()));

        java.util.Set<String> candidatNormalise = new java.util.HashSet<>();
        competencesCandidat.forEach(c -> candidatNormalise.add(normaliser(c)));

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String requise : competencesRequises) {
            if (candidatNormalise.contains(normaliser(requise))) {
                matched.add(requise);
            } else {
                missing.add(requise);
            }
        }

        int skillsScore = competencesRequises.isEmpty()
                ? 100
                : (int) Math.round(100.0 * matched.size() / competencesRequises.size());

        int experienceScore = comparerExperience(cv, offre);
        int educationScore = comparerEducation(cv, offre);
        int languageScore = comparerLangues(cv, offre);
        int locationScore = comparerLocalisation(cv, offre);

        int score = (int) Math.round(
                skillsScore * 0.35
                        + experienceScore * 0.20
                        + educationScore * 0.15
                        + languageScore * 0.15
                        + locationScore * 0.15
        );

        MatchResultDto resultat = new MatchResultDto();
        resultat.setScore(score);
        resultat.setLevel(niveau(score));
        resultat.setSkillsScore(skillsScore);
        resultat.setExperienceScore(experienceScore);
        resultat.setEducationScore(educationScore);
        resultat.setLanguageScore(languageScore);
        resultat.setLocationScore(locationScore);
        resultat.setMatchedSkills(matched);
        resultat.setMissingSkills(missing);
        return resultat;
    }

    private int comparerExperience(CvProfilResponse cv, Offre offre) {
        Integer requis = offre.getExperienceMinAnnees();

        if (requis == null || requis <= 0) {
            return 100;
        }

        double totalMois = 0;

        if (cv.getExperiences() != null) {
            for (ExperienceDto experience : cv.getExperiences()) {
                boolean enCours = experience.isEnCours();
                totalMois += moisEntre(
                        experience.getDateDebutMois(),
                        experience.getDateDebutAnnee(),
                        enCours ? null : experience.getDateFinMois(),
                        enCours ? null : experience.getDateFinAnnee()
                );
            }
        }

        double anneesCandidat = totalMois / 12.0;

        if (anneesCandidat >= requis) {
            return 100;
        }

        if (anneesCandidat <= 0) {
            return 20;
        }

        return (int) Math.round(Math.max(20, Math.min(100, (anneesCandidat / requis) * 100)));
    }

    private double moisEntre(String moisDebut, String anneeDebut, String moisFin, String anneeFin) {
        try {
            if (anneeDebut == null || anneeDebut.isBlank()) {
                return 0;
            }

            int debutAnnee = Integer.parseInt(anneeDebut.trim());
            int debutMois = (moisDebut != null && !moisDebut.isBlank()) ? Integer.parseInt(moisDebut.trim()) : 1;

            int finAnnee;
            int finMois;

            if (anneeFin == null || anneeFin.isBlank()) {
                LocalDate maintenant = LocalDate.now();
                finAnnee = maintenant.getYear();
                finMois = maintenant.getMonthValue();
            } else {
                finAnnee = Integer.parseInt(anneeFin.trim());
                finMois = (moisFin != null && !moisFin.isBlank()) ? Integer.parseInt(moisFin.trim()) : 12;
            }

            int mois = (finAnnee - debutAnnee) * 12 + (finMois - debutMois);
            return Math.max(0, mois);
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private int comparerEducation(CvProfilResponse cv, Offre offre) {
        String requis = offre.getNiveauEtudes();

        if (requis == null || requis.isBlank()) {
            return 100;
        }

        Integer rangRequis = RANG_NIVEAU_ETUDES.get(requis);

        if (rangRequis == null) {
            return 100;
        }

        int rangMax = 0;

        if (cv.getFormations() != null) {
            for (FormationDto formation : cv.getFormations()) {
                Integer rang = RANG_NIVEAU_ETUDES.get(formation.getNiveau());
                if (rang != null && rang > rangMax) {
                    rangMax = rang;
                }
            }
        }

        if (rangMax >= rangRequis) {
            return 100;
        }

        if (rangMax <= 0) {
            return 30;
        }

        return (int) Math.round(Math.max(30, Math.min(100, (rangMax / (double) rangRequis) * 100)));
    }

    private int comparerLangues(CvProfilResponse cv, Offre offre) {
        List<LangueRequiseDto> requises = lireLanguesRequises(offre.getLanguesRequisesJson());

        if (requises.isEmpty()) {
            return 100;
        }

        Map<String, Integer> candidatLangues = new HashMap<>();

        if (cv.getLangues() != null) {
            cv.getLangues().forEach(langue -> {
                Integer rang = RANG_NIVEAU_LANGUE.get(langue.getNiveau());
                if (rang != null) {
                    candidatLangues.merge(normaliser(langue.getLangue()), rang, Math::max);
                }
            });
        }

        int total = 0;

        for (LangueRequiseDto requise : requises) {
            Integer rangCandidat = candidatLangues.get(normaliser(requise.getLangue()));
            int rangRequis = RANG_NIVEAU_LANGUE.getOrDefault(requise.getNiveauMin(), 1);

            if (rangCandidat == null) {
                total += 0;
            } else if (rangCandidat >= rangRequis) {
                total += 100;
            } else {
                total += Math.max(20, (int) Math.round(100.0 * rangCandidat / rangRequis));
            }
        }

        return total / requises.size();
    }

    private int comparerLocalisation(CvProfilResponse cv, Offre offre) {
        String offreLoc = offre.getVille();

        if (offreLoc == null || offreLoc.isBlank()) {
            return 100;
        }

        String candidatLoc = cv.getLocalisation();

        if (candidatLoc == null || candidatLoc.isBlank()) {
            return 50;
        }

        String c = normaliser(candidatLoc);
        String o = normaliser(offreLoc);

        if (c.equals(o)) {
            return 100;
        }

        for (String mot : o.split("[,\\s]+")) {
            if (mot.length() > 2 && c.contains(mot)) {
                return 85;
            }
        }

        for (String mot : c.split("[,\\s]+")) {
            if (mot.length() > 2 && o.contains(mot)) {
                return 85;
            }
        }

        return 40;
    }

    private String niveau(int score) {
        if (score >= 85) {
            return "EXCELLENT";
        }
        if (score >= 70) {
            return "TRES_BON";
        }
        if (score >= 50) {
            return "BON";
        }
        if (score >= 30) {
            return "PARTIEL";
        }
        return "FAIBLE";
    }

    private String normaliser(String valeur) {
        return valeur == null ? "" : valeur.trim().toLowerCase(Locale.FRENCH);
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

    private List<LangueRequiseDto> lireLanguesRequises(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }

        try {
            return objectMapper.readValue(json, new TypeReference<List<LangueRequiseDto>>() {
            });
        } catch (JsonProcessingException exception) {
            return List.of();
        }
    }
}
