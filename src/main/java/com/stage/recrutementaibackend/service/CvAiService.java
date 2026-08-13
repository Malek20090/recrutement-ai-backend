package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stage.recrutementaibackend.dto.CvAiDtos.ChatTurn;
import com.stage.recrutementaibackend.dto.CvAiDtos.CvAiAnalyzeResponse;
import com.stage.recrutementaibackend.dto.CvAiDtos.CvAiBulletsResponse;
import com.stage.recrutementaibackend.dto.CvAiDtos.CvAiRewriteResponse;
import com.stage.recrutementaibackend.dto.CvAiDtos.CvAiSummaryResponse;
import com.stage.recrutementaibackend.dto.CvAiDtos.DetectedCVData;
import com.stage.recrutementaibackend.dto.CvAiDtos.DetectedSkill;
import com.stage.recrutementaibackend.dto.CvDtos.CvProfilResponse;
import com.stage.recrutementaibackend.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class CvAiService {

    private static final Logger log = LoggerFactory.getLogger(CvAiService.class);

    private static final String ANALYZE_SYSTEM_PROMPT = """
            Tu es un assistant qui aide un candidat à compléter son CV à partir d'un texte libre qu'il écrit \
            à propos de son parcours (en français).

            RÈGLES STRICTES (à respecter absolument) :
            1. N'invente JAMAIS une information : entreprise, date, diplôme, technologie, niveau de langue, \
               résultat chiffré ou certification qui n'est pas explicitement mentionnée ou clairement déductible du texte.
            2. Si une information n'est pas connue, utilise la valeur JSON null (ou une liste vide pour les listes).
            3. Si une information est ambiguë, mets-la quand même mais formule-la telle quelle sans l'enjoliver.
            4. Détecte plusieurs expériences, formations, compétences, langues si le texte en contient plusieurs.
            5. Le champ "cvActuel" ci-dessous te donne le contenu déjà présent dans le CV du candidat : ne propose \
               pas une entrée qui duplique une entrée déjà existante (même entreprise + même poste, même diplôme, \
               même compétence, même langue). Si un élément du texte correspond à une expérience déjà existante, \
               mets "correspondExistante": true sur cet élément.
            6. Conserve la langue du candidat (français) dans les champs texte.
            7. Réponds UNIQUEMENT avec un objet JSON valide, sans texte avant ni après, sans balises markdown, \
               respectant exactement le schéma suivant :

            {
              "message": string (une phrase conversationnelle courte résumant ce que tu as trouvé, en français),
              "warnings": string[] (avertissements éventuels, ex: informations ambiguës),
              "suggestions": string[] (suggestions courtes, ex: informations qui pourraient être précisées),
              "detectedData": {
                "personalInfo": { "titreProfessionnel": string|null, "localisation": string|null, \
            "telephone": string|null, "email": string|null, "linkedin": string|null, "github": string|null, \
            "portfolio": string|null } | null,
                "summary": string|null,
                "experiences": [ { "poste": string, "entreprise": string, "lieu": string|null, \
            "typeContrat": "CDI"|"CDD"|"Stage"|"Alternance"|"Freelance"|"Bénévolat"|null, \
            "dateDebutMois": "01".."12"|null, "dateDebutAnnee": string|null, "dateFinMois": string|null, \
            "dateFinAnnee": string|null, "enCours": boolean|null, "missions": string[], "technologies": string[], \
            "correspondExistante": boolean } ],
                "education": [ { "diplome": string, "etablissement": string, "domaine": string|null, \
            "niveau": "Baccalauréat"|"BTS/DUT"|"Licence"|"Master"|"Ingénieur"|"Doctorat"|"Certification"|"Autre"|null, \
            "dateDebutMois": string|null, "dateDebutAnnee": string|null, "dateFinMois": string|null, \
            "dateFinAnnee": string|null, "enCours": boolean|null, "description": string|null } ],
                "technicalSkills": [ { "nom": string, "categorie": "technique", "niveau": number|null } ],
                "softSkills": [ { "nom": string, "categorie": "humaine", "niveau": null } ],
                "projects": [ { "titre": string, "description": string|null, "lien": string|null, \
            "technologies": string[], "dateMois": string|null, "dateAnnee": string|null } ],
                "languages": [ { "langue": string, "niveau": "A1"|"A2"|"B1"|"B2"|"C1"|"C2"|"Natif", \
            "niveauLabel": string|null } ],
                "certifications": [ { "nom": string, "organisme": string|null, "annee": string|null } ],
                "links": [ { "type": "linkedin"|"github"|"portfolio"|"autre", "url": string } ]
              }
            }
            """;

    private static final String REWRITE_SYSTEM_PROMPT = """
            Tu améliores la formulation d'une description de CV en français, pour la rendre plus professionnelle, \
            claire et orientée résultats.
            RÈGLES STRICTES : n'invente aucun fait, aucune technologie, aucun chiffre qui n'est pas déjà présent \
            dans le texte d'origine. Reformule uniquement, sans ajouter d'information nouvelle.
            Réponds UNIQUEMENT avec un objet JSON valide au format { "suggestion": string }, sans texte autour.
            """;

    private static final String BULLETS_SYSTEM_PROMPT = """
            Tu génères entre 3 et 5 points de réalisations professionnelles (bullet points) en français, courts \
            et percutants, pour une expérience de CV, à partir du poste, de l'entreprise et d'une courte description \
            fournis par le candidat.
            RÈGLES STRICTES : n'invente jamais de chiffres, résultats ou technologies qui ne sont pas mentionnés \
            dans les informations fournies. Reste factuel et fidèle au contenu donné.
            Réponds UNIQUEMENT avec un objet JSON valide au format { "bullets": string[] }, sans texte autour.
            """;

    private static final String SUMMARY_SYSTEM_PROMPT = """
            Tu rédiges 2 à 3 propositions différentes de résumé professionnel (2-3 phrases chacune) en français, \
            pour le haut d'un CV, à partir du profil JSON fourni (expériences, compétences, formations, projets, \
            titre professionnel).
            RÈGLES STRICTES : n'invente aucune expérience, compétence ou résultat qui n'apparaît pas dans le profil \
            fourni. Base-toi uniquement sur ces informations.
            Réponds UNIQUEMENT avec un objet JSON valide au format { "suggestions": string[] }, sans texte autour.
            """;

    private final GeminiClient geminiClient;
    private final CvProfilService cvProfilService;
    private final ObjectMapper objectMapper;

    public CvAiService(
            GeminiClient geminiClient,
            CvProfilService cvProfilService,
            ObjectMapper objectMapper
    ) {
        this.geminiClient = geminiClient;
        this.cvProfilService = cvProfilService;
        this.objectMapper = objectMapper;
    }

    public CvAiAnalyzeResponse analyze(Long utilisateurId, String texte, List<ChatTurn> historique) {
        if (texte == null || texte.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "TEXT_REQUIRED", "Le texte est obligatoire.");
        }

        CvProfilResponse cvActuel = cvProfilService.getOrCreate(utilisateurId);
        String contexteCv = resumeCvPourPrompt(cvActuel);

        StringBuilder userMessage = new StringBuilder();

        if (historique != null && !historique.isEmpty()) {
            userMessage.append("Historique de la conversation :\n");
            for (ChatTurn tour : historique) {
                userMessage.append("- ").append(tour.getRole()).append(" : ").append(tour.getContent()).append('\n');
            }
            userMessage.append('\n');
        }

        userMessage.append("cvActuel (pour éviter les doublons) :\n")
                .append(contexteCv)
                .append("\n\nTexte du candidat à analyser :\n")
                .append(texte);

        String reponseBrute = geminiClient.complete(ANALYZE_SYSTEM_PROMPT, userMessage.toString());
        JsonNode racine = parseJson(reponseBrute);

        CvAiAnalyzeResponse response = new CvAiAnalyzeResponse();
        response.setMessage(texteOuDefaut(racine.path("message").asText(null), "Voici ce que j'ai détecté."));
        response.setWarnings(listeDeChaines(racine.path("warnings")));
        response.setSuggestions(listeDeChaines(racine.path("suggestions")));

        DetectedCVData detectedData = convertir(racine.path("detectedData"), DetectedCVData.class);
        if (detectedData == null) {
            detectedData = new DetectedCVData();
        }
        assainir(detectedData);
        response.setDetectedData(detectedData);
        response.setItemsDetectedCount(compterElements(detectedData));

        return response;
    }

    public CvAiRewriteResponse rewrite(String texte, String contexte) {
        if (texte == null || texte.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "TEXT_REQUIRED", "Le texte est obligatoire.");
        }

        String userMessage = (contexte != null && !contexte.isBlank() ? "Contexte : " + contexte + "\n\n" : "")
                + "Texte à améliorer :\n" + texte;

        String reponseBrute = geminiClient.complete(REWRITE_SYSTEM_PROMPT, userMessage);
        JsonNode racine = parseJson(reponseBrute);
        String suggestion = racine.path("suggestion").asText(texte);

        return new CvAiRewriteResponse(texte, suggestion);
    }

    public CvAiBulletsResponse generateBullets(String poste, String entreprise, String description) {
        String userMessage = "Poste : " + valeurOuVide(poste)
                + "\nEntreprise : " + valeurOuVide(entreprise)
                + "\nDescription fournie par le candidat : " + valeurOuVide(description);

        String reponseBrute = geminiClient.complete(BULLETS_SYSTEM_PROMPT, userMessage);
        JsonNode racine = parseJson(reponseBrute);

        return new CvAiBulletsResponse(listeDeChaines(racine.path("bullets")));
    }

    public CvAiSummaryResponse generateSummary(Long utilisateurId) {
        CvProfilResponse cv = cvProfilService.getOrCreate(utilisateurId);
        String profilJson = resumeCvPourPrompt(cv);

        String reponseBrute = geminiClient.complete(SUMMARY_SYSTEM_PROMPT, "Profil du candidat :\n" + profilJson);
        JsonNode racine = parseJson(reponseBrute);

        return new CvAiSummaryResponse(listeDeChaines(racine.path("suggestions")));
    }

    private String resumeCvPourPrompt(CvProfilResponse cv) {
        try {
            var resume = objectMapper.createObjectNode();
            resume.put("titreProfessionnel", cv.getTitreProfessionnel());
            resume.put("aPropos", cv.getaPropos());

            var experiences = resume.putArray("experiences");
            for (var experience : cv.getExperiences()) {
                var noeud = experiences.addObject();
                noeud.put("poste", experience.getPoste());
                noeud.put("entreprise", experience.getEntreprise());
                noeud.put("periode", experience.getDateDebutAnnee() + "-" + experience.getDateFinAnnee());
            }

            var formations = resume.putArray("formations");
            for (var formation : cv.getFormations()) {
                var noeud = formations.addObject();
                noeud.put("diplome", formation.getDiplome());
                noeud.put("etablissement", formation.getEtablissement());
            }

            var competences = resume.putArray("competences");
            for (var competence : cv.getCompetences()) {
                competences.add(competence.getNom());
            }

            var projets = resume.putArray("projets");
            for (var projet : cv.getProjets()) {
                projets.add(projet.getTitre());
            }

            var langues = resume.putArray("langues");
            for (var langue : cv.getLangues()) {
                var noeud = langues.addObject();
                noeud.put("langue", langue.getLangue());
                noeud.put("niveau", langue.getNiveau());
            }

            return objectMapper.writeValueAsString(resume);
        } catch (Exception exception) {
            log.warn("Impossible de sérialiser le résumé du CV pour le prompt IA", exception);
            return "{}";
        }
    }

    private static final Pattern JSON_BLOCK = Pattern.compile("\\{[\\s\\S]*}");

    private JsonNode parseJson(String reponseBrute) {
        String nettoye = reponseBrute.trim();

        if (nettoye.startsWith("```")) {
            nettoye = nettoye.replaceFirst("^```[a-zA-Z]*\\s*", "").replaceFirst("```\\s*$", "");
        }

        try {
            return objectMapper.readTree(nettoye);
        } catch (Exception premiereErreur) {
            Matcher matcher = JSON_BLOCK.matcher(nettoye);
            if (matcher.find()) {
                try {
                    return objectMapper.readTree(matcher.group());
                } catch (Exception secondeErreur) {
                    log.error("Réponse IA illisible : {}", nettoye);
                    throw new BusinessException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "AI_INVALID_RESPONSE",
                            "Le service IA a renvoyé une réponse invalide. Réessayez."
                    );
                }
            }

            log.error("Réponse IA illisible : {}", nettoye);
            throw new BusinessException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI_INVALID_RESPONSE",
                    "Le service IA a renvoyé une réponse invalide. Réessayez."
            );
        }
    }

    private <T> T convertir(JsonNode node, Class<T> type) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }

        try {
            return objectMapper.treeToValue(node, type);
        } catch (Exception exception) {
            log.warn("Impossible de convertir un noeud JSON IA vers {}", type.getSimpleName(), exception);
            return null;
        }
    }

    private List<String> listeDeChaines(JsonNode node) {
        if (node == null || !node.isArray()) {
            return List.of();
        }

        List<String> valeurs = new ArrayList<>();
        for (JsonNode element : node) {
            String texte = element.asText(null);
            if (texte != null && !texte.isBlank()) {
                valeurs.add(texte.trim());
            }
        }
        return valeurs;
    }

    private String texteOuDefaut(String valeur, String defaut) {
        return (valeur == null || valeur.isBlank()) ? defaut : valeur;
    }

    private String valeurOuVide(String valeur) {
        return valeur == null ? "" : valeur;
    }

    private void assainir(DetectedCVData data) {
        data.setExperiences(data.getExperiences().stream()
                .filter(experience -> nonVide(experience.getPoste()) || nonVide(experience.getEntreprise()))
                .peek(experience -> {
                    if (experience.getMissions() == null) {
                        experience.setMissions(List.of());
                    }
                    if (experience.getTechnologies() == null) {
                        experience.setTechnologies(List.of());
                    }
                })
                .collect(Collectors.toList()));

        data.setEducation(data.getEducation().stream()
                .filter(education -> nonVide(education.getDiplome()) || nonVide(education.getEtablissement()))
                .collect(Collectors.toList()));

        data.setTechnicalSkills(nettoyerCompetences(data.getTechnicalSkills(), "technique"));
        data.setSoftSkills(nettoyerCompetences(data.getSoftSkills(), "humaine"));

        data.setProjects(data.getProjects().stream()
                .filter(projet -> nonVide(projet.getTitre()))
                .peek(projet -> {
                    if (projet.getTechnologies() == null) {
                        projet.setTechnologies(List.of());
                    }
                })
                .collect(Collectors.toList()));

        data.setLanguages(data.getLanguages().stream()
                .filter(langue -> nonVide(langue.getLangue()))
                .collect(Collectors.toList()));

        data.setCertifications(data.getCertifications().stream()
                .filter(certification -> nonVide(certification.getNom()))
                .collect(Collectors.toList()));

        data.setLinks(data.getLinks().stream()
                .filter(lien -> nonVide(lien.getUrl()))
                .collect(Collectors.toList()));
    }

    private List<DetectedSkill> nettoyerCompetences(List<DetectedSkill> competences, String categorie) {
        return competences.stream()
                .filter(competence -> nonVide(competence.getNom()))
                .peek(competence -> {
                    competence.setCategorie(categorie);
                    if (competence.getNiveau() != null) {
                        competence.setNiveau(Math.max(0, Math.min(100, competence.getNiveau())));
                    }
                })
                .collect(Collectors.toList());
    }

    private boolean nonVide(String valeur) {
        return valeur != null && !valeur.isBlank();
    }

    private int compterElements(DetectedCVData data) {
        int total = data.getExperiences().size()
                + data.getEducation().size()
                + data.getTechnicalSkills().size()
                + data.getSoftSkills().size()
                + data.getProjects().size()
                + data.getLanguages().size()
                + data.getCertifications().size();

        if (data.getPersonalInfo() != null) {
            total += 1;
        }

        if (data.getSummary() != null && !data.getSummary().isBlank()) {
            total += 1;
        }

        return total;
    }
}
