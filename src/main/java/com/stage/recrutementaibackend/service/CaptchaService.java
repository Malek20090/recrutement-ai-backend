package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stage.recrutementaibackend.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Service
public class CaptchaService {

    private static final Logger log = LoggerFactory.getLogger(CaptchaService.class);

    private final ObjectMapper objectMapper;
    private final Environment environment;
    private final boolean enabled;
    private final boolean allowDisabledInDevelopment;
    private final String secretKey;
    private final String verifyUrl;
    private final double minScore;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public CaptchaService(
            ObjectMapper objectMapper,
            Environment environment,
            @Value("${app.security.captcha.enabled}") boolean enabled,
            @Value("${app.security.captcha.allow-disabled-in-development}") boolean allowDisabledInDevelopment,
            @Value("${app.security.captcha.secret-key}") String secretKey,
            @Value("${app.security.captcha.verify-url}") String verifyUrl,
            @Value("${app.security.captcha.min-score}") double minScore
    ) {
        this.objectMapper = objectMapper;
        this.environment = environment;
        this.enabled = enabled;
        this.allowDisabledInDevelopment = allowDisabledInDevelopment;
        this.secretKey = secretKey;
        this.verifyUrl = verifyUrl;
        this.minScore = minScore;
    }

    public void verifyRegisterToken(String token) {
        if (!enabled) {
            if (isProduction() || !allowDisabledInDevelopment) {
                throw new BusinessException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "CAPTCHA_NOT_CONFIGURED",
                        "La verification CAPTCHA n'est pas configuree.",
                        "captchaToken"
                );
            }
            return;
        }

        if (secretKey == null || secretKey.isBlank()) {
            throw new BusinessException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "CAPTCHA_NOT_CONFIGURED",
                    "La verification CAPTCHA n'est pas configuree.",
                    "captchaToken"
            );
        }

        try {
            String body = "secret=" + encode(secretKey) + "&response=" + encode(token);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(verifyUrl))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            JsonNode json = objectMapper.readTree(response.body());
            boolean success = json.path("success").asBoolean(false);
            double score = json.path("score").asDouble(1.0);
            if (!success || score < minScore) {
                log.warn("Verification reCAPTCHA refusee par Google (http {}) : {}", response.statusCode(), response.body());
                throw invalidCaptcha();
            }
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            log.warn("Impossible de verifier le reCAPTCHA aupres de Google", exception);
            throw invalidCaptcha();
        }
    }

    private boolean isProduction() {
        return Arrays.asList(environment.getActiveProfiles()).contains("prod")
                || Arrays.asList(environment.getActiveProfiles()).contains("production");
    }

    private BusinessException invalidCaptcha() {
        return new BusinessException(
                HttpStatus.BAD_REQUEST,
                "CAPTCHA_INVALID",
                "Le CAPTCHA est invalide.",
                "captchaToken"
        );
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
