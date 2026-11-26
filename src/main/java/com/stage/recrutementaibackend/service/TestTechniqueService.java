package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfWriter;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.BadgeDto;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.CategorieTestResponse;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.ClassementEntryDto;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.CorrectionDto;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.DemarrerTestResponse;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.HistoriqueResultatDto;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.NiveauInfoDto;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.QuestionQuizDto;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.ReponseSoumiseDto;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.ResultatTestResponse;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.SoumettreTestRequest;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.QuestionTest;
import com.stage.recrutementaibackend.entity.ResultatTest;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import com.stage.recrutementaibackend.repository.QuestionTestRepository;
import com.stage.recrutementaibackend.repository.ResultatTestRepository;
import com.stage.recrutementaibackend.repository.ResultatTestRepository.MeilleurScoreParUtilisateur;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Fonctionnalité ajoutée : "Tests techniques" côté candidat. Vrai quiz avec
 * banque de questions (rédigée pour ce projet, voir les migrations V25/V26)
 * et correction serveur : l'index de la bonne réponse et l'explication ne
 * sont jamais envoyés au client avant la soumission des réponses. Le score
 * est calculé ici, jamais côté frontend, et le résultat est réellement
 * enregistré en base. Les badges et le classement sont calculés à la volée
 * à partir des résultats réellement enregistrés — aucune donnée fictive.
 */
@Service
public class TestTechniqueService {

    private static final Map<String, String> LABELS_CATEGORIES = new LinkedHashMap<>();
    private static final Map<String, String> LABELS_NIVEAUX = new LinkedHashMap<>();

    static {
        LABELS_CATEGORIES.put("ANGULAR", "Angular");
        LABELS_CATEGORIES.put("SPRING_BOOT", "Spring Boot");
        LABELS_CATEGORIES.put("SQL", "SQL");
        LABELS_CATEGORIES.put("JAVASCRIPT", "JavaScript / TypeScript");
        LABELS_CATEGORIES.put("GIT", "Git");

        LABELS_NIVEAUX.put("DEBUTANT", "Débutant");
        LABELS_NIVEAUX.put("INTERMEDIAIRE", "Intermédiaire");
        LABELS_NIVEAUX.put("AVANCE", "Avancé");
    }

    private static final int SEUIL_REUSSITE = 70;
    private static final int SECONDES_PAR_QUESTION = 45;
    private static final int CLASSEMENT_TAILLE = 10;

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final DateTimeFormatter FORMAT_DATE_CERTIFICAT =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH);

    private final QuestionTestRepository questionTestRepository;
    private final ResultatTestRepository resultatTestRepository;
    private final CandidatRepository candidatRepository;
    private final ObjectMapper objectMapper;

    public TestTechniqueService(
            QuestionTestRepository questionTestRepository,
            ResultatTestRepository resultatTestRepository,
            CandidatRepository candidatRepository,
            ObjectMapper objectMapper
    ) {
        this.questionTestRepository = questionTestRepository;
        this.resultatTestRepository = resultatTestRepository;
        this.candidatRepository = candidatRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<CategorieTestResponse> getCategories(Authentication authentication) {
        Long utilisateurId = utilisateurId(authentication);

        List<CategorieTestResponse> reponses = new ArrayList<>();
        for (Map.Entry<String, String> entree : LABELS_CATEGORIES.entrySet()) {
            String categorie = entree.getKey();

            CategorieTestResponse reponse = new CategorieTestResponse();
            reponse.setCategorie(categorie);
            reponse.setLabel(entree.getValue());
            reponse.setNombreQuestions((int) questionTestRepository.countByCategorie(categorie));
            reponse.setNiveaux(niveauxDisponibles(categorie));

            resultatTestRepository.findTopByUtilisateurIdAndCategorieOrderByScoreDesc(utilisateurId, categorie)
                    .ifPresent(meilleur -> {
                        reponse.setMeilleurScore(meilleur.getScore());
                        reponse.setCertificatDisponible(meilleur.getScore() >= SEUIL_REUSSITE);
                    });

            List<ResultatTest> historique = resultatTestRepository
                    .findByUtilisateurIdAndCategorieOrderByDatePassageDesc(utilisateurId, categorie);
            if (!historique.isEmpty()) {
                ResultatTest dernier = historique.get(0);
                reponse.setDernierScore(dernier.getScore());
                reponse.setDernierePassage(dernier.getDatePassage() != null
                        ? dernier.getDatePassage().format(FORMAT_DATE)
                        : null);
            }

            reponses.add(reponse);
        }

        return reponses;
    }

    @Transactional(readOnly = true)
    public DemarrerTestResponse demarrerTest(Authentication authentication, String categorie, String niveau) {
        utilisateurId(authentication);
        String categorieValide = categorieValide(categorie);
        String niveauValide = niveauValide(niveau);

        List<QuestionTest> questions = new ArrayList<>(
                questionTestRepository.findByCategorieAndNiveau(categorieValide, niveauValide)
        );
        if (questions.isEmpty()) {
            throw new BusinessException(
                    HttpStatus.NOT_FOUND,
                    "NIVEAU_SANS_QUESTIONS",
                    "Aucune question disponible pour ce niveau."
            );
        }
        Collections.shuffle(questions);

        DemarrerTestResponse reponse = new DemarrerTestResponse();
        reponse.setCategorie(categorieValide);
        reponse.setNiveau(niveauValide);
        reponse.setLabel(LABELS_CATEGORIES.get(categorieValide) + " — " + LABELS_NIVEAUX.get(niveauValide));
        reponse.setDureeSecondes(questions.size() * SECONDES_PAR_QUESTION);
        reponse.setQuestions(questions.stream().map(this::versQuestionQuiz).toList());
        return reponse;
    }

    public ResultatTestResponse soumettreTest(Authentication authentication, SoumettreTestRequest request) {
        Long utilisateurId = utilisateurId(authentication);
        String categorieValide = categorieValide(request != null ? request.getCategorie() : null);
        String niveauValide = niveauValide(request != null ? request.getNiveau() : null);

        List<ReponseSoumiseDto> reponsesSoumises = request != null && request.getReponses() != null
                ? request.getReponses()
                : List.of();

        if (reponsesSoumises.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "REPONSES_MANQUANTES", "Aucune réponse soumise.");
        }

        Map<Long, Integer> choixParQuestion = new HashMap<>();
        for (ReponseSoumiseDto reponse : reponsesSoumises) {
            if (reponse.getQuestionId() != null) {
                choixParQuestion.put(reponse.getQuestionId(), reponse.getIndexChoisi());
            }
        }

        List<QuestionTest> questions = questionTestRepository.findAllById(choixParQuestion.keySet());
        if (questions.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "QUESTIONS_INTROUVABLES", "Questions introuvables.");
        }

        List<CorrectionDto> corrections = new ArrayList<>();
        int bonnesReponses = 0;

        for (QuestionTest question : questions) {
            Integer indexChoisi = choixParQuestion.get(question.getId());
            boolean estCorrect = indexChoisi != null && indexChoisi == question.getIndexReponseCorrecte();
            if (estCorrect) {
                bonnesReponses++;
            }

            CorrectionDto correction = new CorrectionDto();
            correction.setQuestionId(question.getId());
            correction.setEnonce(question.getEnonce());
            correction.setOptions(optionsDepuisJson(question.getOptionsJson()));
            correction.setIndexChoisi(indexChoisi);
            correction.setIndexCorrect(question.getIndexReponseCorrecte());
            correction.setCorrect(estCorrect);
            correction.setExplication(question.getExplication());
            corrections.add(correction);
        }

        int totalQuestions = questions.size();
        int score = Math.round((bonnesReponses * 100f) / totalQuestions);
        boolean reussite = score >= SEUIL_REUSSITE;

        ResultatTest resultat = new ResultatTest();
        resultat.setUtilisateurId(utilisateurId);
        resultat.setCategorie(categorieValide);
        resultat.setNiveau(niveauValide);
        resultat.setScore(score);
        resultat.setBonnesReponses(bonnesReponses);
        resultat.setTotalQuestions(totalQuestions);
        resultatTestRepository.save(resultat);

        boolean certificatDisponible = reussite || resultatTestRepository
                .findTopByUtilisateurIdAndCategorieOrderByScoreDesc(utilisateurId, categorieValide)
                .map(meilleur -> meilleur.getScore() >= SEUIL_REUSSITE)
                .orElse(false);

        ResultatTestResponse reponse = new ResultatTestResponse();
        reponse.setCategorie(categorieValide);
        reponse.setNiveau(niveauValide);
        reponse.setLabel(LABELS_CATEGORIES.get(categorieValide));
        reponse.setScore(score);
        reponse.setBonnesReponses(bonnesReponses);
        reponse.setTotalQuestions(totalQuestions);
        reponse.setReussite(reussite);
        reponse.setCertificatDisponible(certificatDisponible);
        reponse.setCorrections(corrections);
        return reponse;
    }

    @Transactional(readOnly = true)
    public List<HistoriqueResultatDto> getHistorique(Authentication authentication) {
        Long utilisateurId = utilisateurId(authentication);

        return resultatTestRepository.findByUtilisateurIdOrderByDatePassageDesc(utilisateurId)
                .stream()
                .map(this::versHistorique)
                .toList();
    }

    /**
     * Badges de progression : calculés uniquement à partir de l'historique
     * réel des résultats du candidat (jamais de statut inventé ou stocké en
     * dur).
     */
    @Transactional(readOnly = true)
    public List<BadgeDto> getBadges(Authentication authentication) {
        Long utilisateurId = utilisateurId(authentication);
        List<ResultatTest> historique = resultatTestRepository.findByUtilisateurIdOrderByDatePassageDesc(utilisateurId);

        long categoriesReussies = LABELS_CATEGORIES.keySet().stream()
                .filter(categorie -> historique.stream()
                        .anyMatch(resultat -> resultat.getCategorie().equals(categorie) && resultat.getScore() >= SEUIL_REUSSITE))
                .count();
        long categoriesTentees = historique.stream().map(ResultatTest::getCategorie).distinct().count();
        boolean scoreParfait = historique.stream().anyMatch(resultat -> resultat.getScore() == 100);

        List<BadgeDto> badges = new ArrayList<>();
        badges.add(badge(
                "PREMIER_TEST",
                "Premier pas",
                "Passer un premier test technique.",
                "🎯",
                !historique.isEmpty()
        ));
        badges.add(badge(
                "PREMIERE_REUSSITE",
                "Première réussite",
                "Obtenir au moins 70% à un test technique.",
                "✅",
                categoriesReussies >= 1
        ));
        badges.add(badge(
                "SCORE_PARFAIT",
                "Sans-faute",
                "Obtenir 100% de bonnes réponses à un test.",
                "🏆",
                scoreParfait
        ));
        badges.add(badge(
                "TOUTES_CATEGORIES_TESTEES",
                "Exploration complète",
                "Passer au moins un test dans les " + LABELS_CATEGORIES.size() + " catégories.",
                "🧭",
                categoriesTentees >= LABELS_CATEGORIES.size()
        ));
        badges.add(badge(
                "TOUTES_CATEGORIES_CERTIFIEES",
                "Polyvalent certifié",
                "Réussir (≥ 70%) les " + LABELS_CATEGORIES.size() + " catégories de test.",
                "🎓",
                categoriesReussies >= LABELS_CATEGORIES.size()
        ));
        badges.add(badge(
                "DIX_TESTS",
                "Persévérant",
                "Passer au moins 10 tests techniques au total.",
                "🔥",
                historique.size() >= 10
        ));

        return badges;
    }

    /**
     * Classement (leaderboard) anonymisé : agrège le meilleur score de
     * chaque candidat ayant réellement passé un test de cette catégorie. Les
     * autres candidats ne sont jamais nommés, seule la ligne du candidat
     * connecté est identifiée ("Vous").
     */
    @Transactional(readOnly = true)
    public List<ClassementEntryDto> getClassement(Authentication authentication, String categorie) {
        Long utilisateurId = utilisateurId(authentication);
        String categorieValide = categorieValide(categorie);

        List<MeilleurScoreParUtilisateur> classement =
                resultatTestRepository.trouverMeilleursScoresParCategorie(categorieValide);

        List<ClassementEntryDto> entrees = new ArrayList<>();
        int rang = 0;
        ClassementEntryDto entreeUtilisateur = null;

        for (MeilleurScoreParUtilisateur ligne : classement) {
            rang++;
            boolean estUtilisateurCourant = ligne.getUtilisateurId().equals(utilisateurId);

            ClassementEntryDto entree = new ClassementEntryDto();
            entree.setRang(rang);
            entree.setLabel(estUtilisateurCourant ? "Vous" : "Candidat anonyme");
            entree.setScore(ligne.getMeilleurScore());
            entree.setVousMeme(estUtilisateurCourant);

            if (estUtilisateurCourant) {
                entreeUtilisateur = entree;
            }
            if (rang <= CLASSEMENT_TAILLE) {
                entrees.add(entree);
            }
        }

        if (entreeUtilisateur != null && entreeUtilisateur.getRang() > CLASSEMENT_TAILLE) {
            entrees.add(entreeUtilisateur);
        }

        return entrees;
    }

    /**
     * Génère un vrai certificat PDF (OpenPDF) pour une catégorie où le
     * candidat a obtenu au moins {@value #SEUIL_REUSSITE}% à un test. Refuse
     * la génération si aucun résultat ne l'atteint — jamais de certificat
     * pour un score qui n'existe pas.
     */
    @Transactional(readOnly = true)
    public byte[] genererCertificat(Authentication authentication, String categorie) {
        Long utilisateurId = utilisateurId(authentication);
        String categorieValide = categorieValide(categorie);

        ResultatTest meilleur = resultatTestRepository
                .findTopByUtilisateurIdAndCategorieOrderByScoreDesc(utilisateurId, categorieValide)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "AUCUN_RESULTAT",
                        "Aucun test passé pour cette catégorie."
                ));

        if (meilleur.getScore() < SEUIL_REUSSITE) {
            throw new BusinessException(
                    HttpStatus.FORBIDDEN,
                    "SEUIL_NON_ATTEINT",
                    "Le score minimum de " + SEUIL_REUSSITE + "% n'est pas encore atteint pour cette catégorie."
            );
        }

        Candidat candidat = candidatRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "CANDIDAT_INTROUVABLE",
                        "Profil candidat introuvable pour cet utilisateur."
                ));

        String nomComplet = ((candidat.getPrenom() != null ? candidat.getPrenom() : "")
                + " " + (candidat.getNom() != null ? candidat.getNom() : "")).trim();
        if (nomComplet.isEmpty()) {
            nomComplet = "Candidat";
        }

        return construirePdfCertificat(
                nomComplet,
                LABELS_CATEGORIES.get(categorieValide),
                meilleur.getScore(),
                meilleur.getDatePassage() != null ? meilleur.getDatePassage().format(FORMAT_DATE_CERTIFICAT) : ""
        );
    }

    private byte[] construirePdfCertificat(String nomCandidat, String labelCategorie, int score, String dateFormatee) {
        Document document = new Document(PageSize.A4.rotate(), 40, 40, 60, 60);
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, sortie);
            document.open();

            Color couleurPrimaire = new Color(37, 99, 235);
            Color couleurTexte = new Color(30, 41, 59);
            Color couleurTexteClair = new Color(100, 116, 139);

            PdfContentByte contenu = writer.getDirectContent();
            Rectangle page = document.getPageSize();
            contenu.setColorStroke(couleurPrimaire);
            contenu.setLineWidth(3f);
            contenu.rectangle(24, 24, page.getWidth() - 48, page.getHeight() - 48);
            contenu.stroke();
            contenu.setLineWidth(0.75f);
            contenu.rectangle(32, 32, page.getWidth() - 64, page.getHeight() - 64);
            contenu.stroke();

            Font policeEntete = FontFactory.getFont(FontFactory.HELVETICA, 12, Font.NORMAL, couleurTexteClair);
            Font policeTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 32, Font.BOLD, couleurPrimaire);
            Font policeSousTitre = FontFactory.getFont(FontFactory.HELVETICA, 15, Font.NORMAL, couleurTexteClair);
            Font policeNom = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 26, Font.BOLD, couleurTexte);
            Font policeCorps = FontFactory.getFont(FontFactory.HELVETICA, 14, Font.NORMAL, couleurTexte);
            Font policeScore = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Font.BOLD, couleurPrimaire);
            Font policePied = FontFactory.getFont(FontFactory.HELVETICA, 11, Font.NORMAL, couleurTexteClair);

            Paragraph entete = new Paragraph("PLATEFORME DE RECRUTEMENT IA", policeEntete);
            entete.setAlignment(Element.ALIGN_CENTER);
            entete.setSpacingBefore(20);
            document.add(entete);

            Paragraph titre = new Paragraph("Certificat de Réussite", policeTitre);
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingBefore(30);
            document.add(titre);

            Paragraph sousTitre = new Paragraph("Ce certificat est décerné à", policeSousTitre);
            sousTitre.setAlignment(Element.ALIGN_CENTER);
            sousTitre.setSpacingBefore(30);
            document.add(sousTitre);

            Paragraph nom = new Paragraph(nomCandidat, policeNom);
            nom.setAlignment(Element.ALIGN_CENTER);
            nom.setSpacingBefore(12);
            document.add(nom);

            Paragraph corps = new Paragraph();
            corps.add(new Phrase("pour avoir réussi le test technique de ", policeCorps));
            corps.add(new Phrase(labelCategorie, policeScore));
            corps.setAlignment(Element.ALIGN_CENTER);
            corps.setSpacingBefore(24);
            document.add(corps);

            Paragraph scoreParagraphe = new Paragraph("Score obtenu : " + score + " %", policeScore);
            scoreParagraphe.setAlignment(Element.ALIGN_CENTER);
            scoreParagraphe.setSpacingBefore(14);
            document.add(scoreParagraphe);

            Paragraph date = new Paragraph(
                    dateFormatee.isEmpty() ? "" : "Délivré le " + dateFormatee,
                    policePied
            );
            date.setAlignment(Element.ALIGN_CENTER);
            date.setSpacingBefore(40);
            document.add(date);

            document.close();
        } catch (com.lowagie.text.DocumentException exception) {
            throw new RuntimeException("Impossible de générer le certificat PDF", exception);
        }

        return sortie.toByteArray();
    }

    private BadgeDto badge(String code, String label, String description, String icone, boolean obtenu) {
        BadgeDto badge = new BadgeDto();
        badge.setCode(code);
        badge.setLabel(label);
        badge.setDescription(description);
        badge.setIcone(icone);
        badge.setObtenu(obtenu);
        return badge;
    }

    private List<NiveauInfoDto> niveauxDisponibles(String categorie) {
        List<NiveauInfoDto> niveaux = new ArrayList<>();
        for (Map.Entry<String, String> entree : LABELS_NIVEAUX.entrySet()) {
            NiveauInfoDto dto = new NiveauInfoDto();
            dto.setNiveau(entree.getKey());
            dto.setLabel(entree.getValue());
            dto.setNombreQuestions((int) questionTestRepository.countByCategorieAndNiveau(categorie, entree.getKey()));
            niveaux.add(dto);
        }
        return niveaux;
    }

    private Long utilisateurId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }

    private String categorieValide(String categorie) {
        if (categorie == null || !LABELS_CATEGORIES.containsKey(categorie.toUpperCase())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "CATEGORIE_INVALIDE", "Catégorie de test inconnue.");
        }
        return categorie.toUpperCase();
    }

    private String niveauValide(String niveau) {
        if (niveau == null || !LABELS_NIVEAUX.containsKey(niveau.toUpperCase())) {
            return "INTERMEDIAIRE";
        }
        return niveau.toUpperCase();
    }

    private QuestionQuizDto versQuestionQuiz(QuestionTest question) {
        QuestionQuizDto dto = new QuestionQuizDto();
        dto.setId(question.getId());
        dto.setEnonce(question.getEnonce());
        dto.setOptions(optionsDepuisJson(question.getOptionsJson()));
        return dto;
    }

    private HistoriqueResultatDto versHistorique(ResultatTest resultat) {
        HistoriqueResultatDto dto = new HistoriqueResultatDto();
        dto.setId(resultat.getId());
        dto.setCategorie(resultat.getCategorie());
        dto.setNiveau(resultat.getNiveau());
        dto.setLabel(LABELS_CATEGORIES.get(resultat.getCategorie()));
        dto.setScore(resultat.getScore());
        dto.setBonnesReponses(resultat.getBonnesReponses());
        dto.setTotalQuestions(resultat.getTotalQuestions());
        dto.setDatePassage(resultat.getDatePassage() != null ? resultat.getDatePassage().format(FORMAT_DATE) : null);
        return dto;
    }

    private List<String> optionsDepuisJson(String optionsJson) {
        try {
            return objectMapper.readValue(optionsJson, new TypeReference<List<String>>() {
            });
        } catch (IOException exception) {
            return List.of();
        }
    }
}
