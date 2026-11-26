package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.stage.recrutementaibackend.dto.AssistantOffreDtos.AssistantOffreResponse;
import com.stage.recrutementaibackend.dto.AssistantOffreDtos.ChatTurn;
import com.stage.recrutementaibackend.dto.OffreDtos.LangueRequiseDto;
import com.stage.recrutementaibackend.dto.OffreDtos.MatchResultDto;
import com.stage.recrutementaibackend.entity.Offre;
import com.stage.recrutementaibackend.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fonctionnalité ajoutée (refonte page détail offre candidat, item "Assistant
 * IA" — conditionné à la disponibilité de l'infrastructure IA, déjà en place
 * pour /api/cv/ai via GeminiClient). Répond aux questions du candidat sur une
 * offre précise en se basant UNIQUEMENT sur les données réelles de l'offre et
 * sur le score de compatibilité calculé par MatchingService (via
 * OffreService, sans dupliquer la logique de matching). Aucune information
 * sur l'entreprise ou l'offre n'est inventée : tout ce que le modèle reçoit
 * vient de la base de données.
 */
@Service
public class AssistantOffreService {

    private static final Logger log = LoggerFactory.getLogger(AssistantOffreService.class);

    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant IA d'une plateforme de recrutement. Tu aides UN candidat à comprendre UNE offre \
            d'emploi précise et sa compatibilité avec son profil, en français.

            RÈGLES STRICTES (à respecter absolument) :
            1. Base-toi UNIQUEMENT sur les informations fournies dans le contexte JSON (l'offre réelle et le score \
               de compatibilité réel déjà calculé). N'invente JAMAIS une information sur l'entreprise, le salaire, \
               les avantages ou les compétences qui n'est pas présente dans ce contexte.
            2. Si tu ne connais pas la réponse à partir du contexte fourni, dis-le clairement plutôt que d'inventer.
            3. Reste concis : 2 à 5 phrases maximum par réponse.
            4. Ne donne aucun conseil juridique, médical ou financier. Reste centré sur l'offre et l'employabilité \
               du candidat pour ce poste.
            5. Réponds UNIQUEMENT avec un objet JSON valide, sans texte avant ni après, sans balises markdown, \
               respectant exactement le schéma suivant :

            {
              "reponse": string (ta réponse conversationnelle à la question du candidat, en français),
              "suggestions": string[] (2 à 3 questions de suivi courtes et pertinentes que le candidat pourrait \
            poser ensuite à propos de cette offre)
            }
            """;

    private final GeminiClient geminiClient;
    private final OffreService offreService;
    private final ObjectMapper objectMapper;

    public AssistantOffreService(
            GeminiClient geminiClient,
            OffreService offreService,
            ObjectMapper objectMapper
    ) {
        this.geminiClient = geminiClient;
        this.offreService = offreService;
        this.objectMapper = objectMapper;
    }

    public AssistantOffreResponse repondre(
            Long utilisateurId,
            Long offreId,
            String question,
            List<ChatTurn> historique
    ) {
        if (question == null || question.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "QUESTION_REQUIRED", "La question est obligatoire.");
        }

        Offre offre = offreService.getOffreById(offreId);
        MatchResultDto match = offreService.calculerMatch(utilisateurId, offreId);

        String contexteJson = construireContexte(offre, match);

        StringBuilder userMessage = new StringBuilder();

        if (historique != null && !historique.isEmpty()) {
            userMessage.append("Historique de la conversation :\n");
            for (ChatTurn tour : historique) {
                userMessage.append("- ").append(tour.getRole()).append(" : ").append(tour.getContent()).append('\n');
            }
            userMessage.append('\n');
        }

        userMessage.append("Contexte de l'offre et de la compatibilité (JSON) :\n")
                .append(contexteJson)
                .append("\n\nQuestion du candidat :\n")
                .append(question);

        String reponseBrute = geminiClient.complete(SYSTEM_PROMPT, userMessage.toString());
        JsonNode racine = parseJson(reponseBrute);

        String reponse = racine.path("reponse").asText(null);
        if (reponse == null || reponse.isBlank()) {
            reponse = "Je n'ai pas pu formuler de réponse claire, pouvez-vous reformuler votre question ?";
        }

        return new AssistantOffreResponse(reponse, listeDeChaines(racine.path("suggestions")));
    }

    private String construireContexte(Offre offre, MatchResultDto match) {
        try {
            ObjectNode contexte = objectMapper.createObjectNode();

            ObjectNode offreNode = contexte.putObject("offre");
            offreNode.put("titre", offre.getTitre());
            offreNode.put("entreprise", offre.getEntreprise());
            offreNode.put("ville", offre.getVille());
            offreNode.put("typeContrat", offre.getTypeContrat());
            offreNode.put("modeTravail", offre.getModeTravail());
            offreNode.put("niveauExperience", offre.getNiveauExperience());
            offreNode.put("experienceMinAnnees", offre.getExperienceMinAnnees());
            offreNode.put("niveauEtudes", offre.getNiveauEtudes());
            offreNode.put("description", offre.getDescription());
            offreNode.put("dateExpiration", offre.getDateExpiration());

            if (offre.getSalaireMin() != null || offre.getSalaireMax() != null) {
                offreNode.put("salaireMin", offre.getSalaireMin());
                offreNode.put("salaireMax", offre.getSalaireMax());
            } else {
                offreNode.put("salaire", offre.getSalaire());
            }

            ajouterListe(offreNode, "responsabilites", lireListe(offre.getResponsabilitesJson()));
            ajouterListe(offreNode, "prerequis", lireListe(offre.getPrerequisJson()));
            ajouterListe(offreNode, "competencesObligatoires", lireListe(offre.getCompetencesObligatoiresJson()));
            ajouterListe(offreNode, "competencesSouhaitees", lireListe(offre.getCompetencesSouhaiteesJson()));
            ajouterListe(offreNode, "avantages", lireListe(offre.getAvantagesJson()));
            ajouterListe(offreNode, "languesRequises", lireLanguesRequises(offre.getLanguesRequisesJson())
                    .stream()
                    .map(langue -> langue.getLangue() + " (" + langue.getNiveauMin() + ")")
                    .toList());

            ObjectNode matchNode = contexte.putObject("compatibiliteCandidat");
            matchNode.put("score", match.getScore());
            matchNode.put("niveau", match.getLevel());
            matchNode.put("scoreCompetences", match.getSkillsScore());
            matchNode.put("scoreExperience", match.getExperienceScore());
            matchNode.put("scoreFormation", match.getEducationScore());
            matchNode.put("scoreLangues", match.getLanguageScore());
            matchNode.put("scoreLocalisation", match.getLocationScore());
            ajouterListe(matchNode, "competencesCorrespondantes", match.getMatchedSkills());
            ajouterListe(matchNode, "competencesManquantes", match.getMissingSkills());

            return objectMapper.writeValueAsString(contexte);
        } catch (Exception exception) {
            log.warn("Impossible de sérialiser le contexte de l'offre pour l'assistant IA", exception);
            return "{}";
        }
    }

    private void ajouterListe(ObjectNode noeud, String champ, List<String> valeurs) {
        var tableau = noeud.putArray(champ);
        if (valeurs != null) {
            valeurs.forEach(tableau::add);
        }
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
}
