package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.stage.recrutementaibackend.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;

@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private final ObjectMapper objectMapper;
    private final RestClient restClient;
    private final String apiKey;
    private final String model;
    private final int maxTokens;

    public GeminiClient(
            ObjectMapper objectMapper,
            @Value("${gemini.api-key}") String apiKey,
            @Value("${gemini.base-url}") String baseUrl,
            @Value("${gemini.model}") String model,
            @Value("${gemini.max-tokens}") int maxTokens,
            @Value("${gemini.timeout-ms}") long timeoutMs
    ) {
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.model = model;
        this.maxTokens = maxTokens;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(clientHttpRequestFactory(Duration.ofMillis(timeoutMs)))
                .build();
    }

    private static org.springframework.http.client.ClientHttpRequestFactory clientHttpRequestFactory(Duration timeout) {
        var factory = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) timeout.toMillis());
        factory.setReadTimeout((int) timeout.toMillis());
        return factory;
    }

    /**
     * Sends a single-turn request with a system prompt and returns the concatenated text content.
     */
    public String complete(String systemPrompt, String userMessage) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new BusinessException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI_NOT_CONFIGURED",
                    "L'assistant IA n'est pas configuré (clé API manquante)."
            );
        }

        ObjectNode body = objectMapper.createObjectNode();

        ObjectNode systemInstruction = body.putObject("system_instruction");
        ArrayNode systemParts = systemInstruction.putArray("parts");
        systemParts.addObject().put("text", systemPrompt);

        ArrayNode contents = body.putArray("contents");
        ObjectNode userTurn = contents.addObject();
        userTurn.put("role", "user");
        ArrayNode userParts = userTurn.putArray("parts");
        userParts.addObject().put("text", userMessage);

        ObjectNode generationConfig = body.putObject("generationConfig");
        generationConfig.put("maxOutputTokens", maxTokens);
        generationConfig.put("temperature", 0.3);
        generationConfig.put("responseMimeType", "application/json");

        try {
            String rawResponse = restClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/{model}:generateContent")
                            .queryParam("key", apiKey)
                            .build(model))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(body))
                    .retrieve()
                    .body(String.class);

            return extractText(objectMapper.readTree(rawResponse));
        } catch (RestClientResponseException exception) {
            log.error(
                    "Gemini API error {} : {}",
                    exception.getStatusCode(),
                    exception.getResponseBodyAsString()
            );
            throw new BusinessException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI_SERVICE_ERROR",
                    "Le service IA est momentanément indisponible. Réessayez dans quelques instants."
            );
        } catch (Exception exception) {
            log.error("Gemini API call failed", exception);
            throw new BusinessException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI_SERVICE_ERROR",
                    "Le service IA est momentanément indisponible. Réessayez dans quelques instants."
            );
        }
    }

    private String extractText(JsonNode response) {
        JsonNode candidates = response != null ? response.path("candidates") : null;

        if (candidates == null || !candidates.isArray() || candidates.isEmpty()) {
            throw new BusinessException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI_EMPTY_RESPONSE",
                    "Réponse vide du service IA."
            );
        }

        StringBuilder texte = new StringBuilder();
        JsonNode parts = candidates.get(0).path("content").path("parts");

        if (parts.isArray()) {
            for (JsonNode bloc : parts) {
                if (bloc.hasNonNull("text")) {
                    texte.append(bloc.get("text").asText());
                }
            }
        }

        if (texte.isEmpty()) {
            throw new BusinessException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI_EMPTY_RESPONSE",
                    "Réponse vide du service IA."
            );
        }

        return texte.toString();
    }
}
