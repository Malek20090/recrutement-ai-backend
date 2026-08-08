package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.WebAuthnDtos;
import com.stage.recrutementaibackend.entity.WebAuthnChallenge;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.WebAuthnChallengeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
public class WebAuthnService {

    private final WebAuthnChallengeRepository challengeRepository;
    private final TokenHashService tokenHashService;
    private final String rpId;
    private final String rpName;
    private final List<String> allowedOrigins;

    public WebAuthnService(
            WebAuthnChallengeRepository challengeRepository,
            TokenHashService tokenHashService,
            @Value("${app.webauthn.rp-id}") String rpId,
            @Value("${app.webauthn.rp-name}") String rpName,
            @Value("${app.webauthn.allowed-origins}") String allowedOrigins
    ) {
        this.challengeRepository = challengeRepository;
        this.tokenHashService = tokenHashService;
        this.rpId = rpId;
        this.rpName = rpName;
        this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .toList();
    }

    @Transactional
    public WebAuthnDtos.OptionsResponse createOptions(
            WebAuthnDtos.OptionsRequest request,
            String type
    ) {
        String origin = originOrDefault(request.getOrigin());
        validateOrigin(origin);
        String challenge = tokenHashService.generateOpaqueToken();

        WebAuthnChallenge stored = new WebAuthnChallenge();
        stored.setChallengeHash(tokenHashService.hash(challenge));
        stored.setType(type);
        stored.setEmail(request.getEmail().trim().toLowerCase(Locale.ROOT));
        stored.setOrigin(origin);
        stored.setExpiresAt(Instant.now().plusSeconds(120));
        challengeRepository.save(stored);

        return new WebAuthnDtos.OptionsResponse(
                challenge,
                rpId,
                rpName,
                request.getEmail(),
                request.getEmail(),
                120000,
                allowedOrigins
        );
    }

    @Transactional
    public void verify(
            WebAuthnDtos.VerifyRequest request,
            String expectedType
    ) {
        validateOrigin(request.getOrigin());
        WebAuthnChallenge challenge = challengeRepository
                .findByChallengeHash(tokenHashService.hash(request.getChallenge()))
                .orElseThrow(() -> invalid("Challenge WebAuthn invalide."));

        if (!challenge.getType().equals(expectedType)) {
            throw invalid("Challenge WebAuthn invalide.");
        }
        if (!challenge.getOrigin().equals(request.getOrigin())) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "WEBAUTHN_ORIGIN_INVALID",
                    "L'origine WebAuthn est invalide.",
                    "origin"
            );
        }
        if (challenge.getConsumedAt() != null) {
            throw invalid("Challenge WebAuthn deja consomme.");
        }
        if (challenge.getExpiresAt().isBefore(Instant.now())) {
            throw invalid("Challenge WebAuthn expire.");
        }

        challenge.setConsumedAt(Instant.now());
        throw new BusinessException(
                HttpStatus.BAD_REQUEST,
                "WEBAUTHN_RESPONSE_INVALID",
                "La reponse WebAuthn n'a pas ete verifiee cryptographiquement."
        );
    }

    private String originOrDefault(String origin) {
        if (origin == null || origin.isBlank()) {
            return allowedOrigins.isEmpty() ? "" : allowedOrigins.get(0);
        }
        return origin;
    }

    private void validateOrigin(String origin) {
        if (!allowedOrigins.contains(origin)) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "WEBAUTHN_ORIGIN_INVALID",
                    "L'origine WebAuthn est invalide.",
                    "origin"
            );
        }
    }

    private BusinessException invalid(String message) {
        return new BusinessException(
                HttpStatus.BAD_REQUEST,
                "WEBAUTHN_CHALLENGE_INVALID",
                message
        );
    }
}
