package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stage.recrutementaibackend.dto.LoginResponse;
import com.stage.recrutementaibackend.dto.WebAuthnDtos;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.entity.WebAuthnChallenge;
import com.stage.recrutementaibackend.entity.WebAuthnCredential;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import com.stage.recrutementaibackend.repository.WebAuthnChallengeRepository;
import com.stage.recrutementaibackend.repository.WebAuthnCredentialRepository;
import com.webauthn4j.WebAuthnManager;
import com.webauthn4j.converter.AttestationObjectConverter;
import com.webauthn4j.converter.exception.DataConversionException;
import com.webauthn4j.converter.util.ObjectConverter;
import com.webauthn4j.credential.CredentialRecord;
import com.webauthn4j.credential.CredentialRecordImpl;
import com.webauthn4j.data.AuthenticationData;
import com.webauthn4j.data.AuthenticationParameters;
import com.webauthn4j.data.PublicKeyCredentialParameters;
import com.webauthn4j.data.PublicKeyCredentialType;
import com.webauthn4j.data.RegistrationData;
import com.webauthn4j.data.RegistrationParameters;
import com.webauthn4j.data.attestation.AttestationObject;
import com.webauthn4j.data.attestation.statement.COSEAlgorithmIdentifier;
import com.webauthn4j.data.client.Origin;
import com.webauthn4j.data.client.challenge.DefaultChallenge;
import com.webauthn4j.server.ServerProperty;
import com.webauthn4j.verifier.exception.VerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Enregistrement et authentification WebAuthn (Passkey / Face ID / empreinte)
 * avec verification cryptographique reelle via la librairie webauthn4j.
 *
 * Flux :
 *  - REGISTER : appele juste apres la creation reussie du compte (formulaire
 *    d'inscription complet, y compris mot de passe). Le mot de passe reste
 *    donc toujours disponible comme methode de connexion de secours, et la
 *    Passkey s'ajoute comme methode alternative.
 *  - AUTHENTICATE : utilise depuis la page de connexion, a la place du mot
 *    de passe, une fois qu'au moins une Passkey a ete enregistree pour le
 *    compte.
 */
@Service
public class WebAuthnService {

    private static final long CHALLENGE_TTL_SECONDS = 120;
    private static final long TIMEOUT_MILLIS = 120_000;

    private final WebAuthnChallengeRepository challengeRepository;
    private final WebAuthnCredentialRepository credentialRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final TokenHashService tokenHashService;
    private final AuthService authService;
    private final String rpId;
    private final String rpName;
    private final List<String> allowedOrigins;

    private final ObjectConverter objectConverter = new ObjectConverter();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WebAuthnManager webAuthnManager = WebAuthnManager.createNonStrictWebAuthnManager(objectConverter);
    private final AttestationObjectConverter attestationObjectConverter = new AttestationObjectConverter(objectConverter);

    private static final List<PublicKeyCredentialParameters> PUB_KEY_CRED_PARAMS = List.of(
            new PublicKeyCredentialParameters(PublicKeyCredentialType.PUBLIC_KEY, COSEAlgorithmIdentifier.ES256),
            new PublicKeyCredentialParameters(PublicKeyCredentialType.PUBLIC_KEY, COSEAlgorithmIdentifier.RS256)
    );

    public WebAuthnService(
            WebAuthnChallengeRepository challengeRepository,
            WebAuthnCredentialRepository credentialRepository,
            UtilisateurRepository utilisateurRepository,
            TokenHashService tokenHashService,
            AuthService authService,
            @Value("${app.webauthn.rp-id}") String rpId,
            @Value("${app.webauthn.rp-name}") String rpName,
            @Value("${app.webauthn.allowed-origins}") String allowedOrigins
    ) {
        this.challengeRepository = challengeRepository;
        this.credentialRepository = credentialRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.tokenHashService = tokenHashService;
        this.authService = authService;
        this.rpId = rpId;
        this.rpName = rpName;
        this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .toList();
    }

    @Transactional
    public Map<String, Object> createOptions(
            WebAuthnDtos.OptionsRequest request,
            String type
    ) {
        String origin = originOrDefault(request.getOrigin());
        validateOrigin(origin);
        String email = normalizeEmail(request.getEmail());
        String challenge = tokenHashService.generateOpaqueToken();

        WebAuthnChallenge stored = new WebAuthnChallenge();
        stored.setChallengeHash(tokenHashService.hash(challenge));
        stored.setType(type);
        stored.setEmail(email);
        stored.setOrigin(origin);
        stored.setExpiresAt(Instant.now().plusSeconds(CHALLENGE_TTL_SECONDS));
        challengeRepository.save(stored);

        if ("REGISTER".equals(type)) {
            return buildRegistrationOptions(challenge, email);
        }
        return buildAuthenticationOptions(challenge, email);
    }

    /**
     * Verifie l'enregistrement d'une nouvelle Passkey pour un compte deja
     * existant (le compte est cree normalement, avec mot de passe, avant cet
     * appel).
     */
    @Transactional
    public void verifyRegistration(WebAuthnDtos.VerifyRequest request) {
        WebAuthnChallenge challenge = consumeChallenge(request, "REGISTER");

        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(challenge.getEmail())
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "USER_NOT_FOUND",
                        "Aucun compte ne correspond a cet email. Creez d'abord votre compte."
                ));

        String responseJson = toJson(request.getCredential());
        Origin origin = new Origin(request.getOrigin());
        ServerProperty serverProperty = ServerProperty.builder()
                .origin(origin)
                .rpId(rpId)
                .challenge(new DefaultChallenge(request.getChallenge()))
                .build();

        RegistrationData registrationData;
        try {
            registrationData = webAuthnManager.parseRegistrationResponseJSON(responseJson);
        } catch (DataConversionException exception) {
            throw invalidResponse("Reponse WebAuthn illisible.");
        }

        RegistrationParameters registrationParameters = new RegistrationParameters(
                serverProperty,
                PUB_KEY_CRED_PARAMS,
                false,
                true
        );

        try {
            webAuthnManager.verify(registrationData, registrationParameters);
        } catch (VerificationException exception) {
            throw invalidResponse("La reponse WebAuthn n'a pas ete verifiee cryptographiquement.");
        }

        Map<String, Object> responseMap = credentialField(request.getCredential());
        String credentialId = (String) request.getCredential().get("id");
        String attestationObjectB64 = (String) responseMap.get("attestationObject");

        if (credentialId == null || credentialId.isBlank() || attestationObjectB64 == null) {
            throw invalidResponse("Reponse WebAuthn incomplete.");
        }

        if (credentialRepository.findByCredentialId(credentialId).isPresent()) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "WEBAUTHN_CREDENTIAL_ALREADY_REGISTERED",
                    "Cette Passkey est deja enregistree."
            );
        }

        Object transportsValue = responseMap.get("transports");
        String transports = transportsValue instanceof List<?> list
                ? String.join(",", list.stream().map(String::valueOf).toList())
                : null;

        WebAuthnCredential credential = new WebAuthnCredential();
        credential.setUtilisateur(utilisateur);
        credential.setCredentialId(credentialId);
        credential.setAttestationObjectB64(attestationObjectB64);
        credential.setSignCount(extractSignCount(registrationData));
        credential.setTransports(transports);
        credentialRepository.save(credential);
    }

    /**
     * Verifie une connexion via Passkey et renvoie une session complete
     * (identique a une connexion classique par mot de passe).
     */
    @Transactional
    public LoginResponse verifyAuthentication(WebAuthnDtos.VerifyRequest request) {
        WebAuthnChallenge challenge = consumeChallenge(request, "AUTHENTICATE");

        String credentialId = (String) request.getCredential().get("id");
        if (credentialId == null || credentialId.isBlank()) {
            throw invalidResponse("Reponse WebAuthn incomplete.");
        }

        WebAuthnCredential stored = credentialRepository.findByCredentialId(credentialId)
                .orElseThrow(() -> invalidResponse("Passkey inconnue."));

        if (!stored.getUtilisateur().getEmail().equalsIgnoreCase(challenge.getEmail())) {
            throw invalidResponse("Cette Passkey ne correspond pas a ce compte.");
        }

        String responseJson = toJson(request.getCredential());
        Origin origin = new Origin(request.getOrigin());
        ServerProperty serverProperty = ServerProperty.builder()
                .origin(origin)
                .rpId(rpId)
                .challenge(new DefaultChallenge(request.getChallenge()))
                .build();

        AuthenticationData authenticationData;
        try {
            authenticationData = webAuthnManager.parseAuthenticationResponseJSON(responseJson);
        } catch (DataConversionException exception) {
            throw invalidResponse("Reponse WebAuthn illisible.");
        }

        CredentialRecord credentialRecord = toCredentialRecord(stored);

        AuthenticationParameters authenticationParameters = new AuthenticationParameters(
                serverProperty,
                credentialRecord,
                null,
                false,
                true
        );

        try {
            webAuthnManager.verify(authenticationData, authenticationParameters);
        } catch (VerificationException exception) {
            throw invalidResponse("La reponse WebAuthn n'a pas ete verifiee cryptographiquement.");
        }

        stored.setSignCount(authenticationData.getAuthenticatorData().getSignCount());
        stored.setLastUsedAt(Instant.now());
        credentialRepository.save(stored);

        return authService.issueTokens(stored.getUtilisateur());
    }

    private Map<String, Object> buildRegistrationOptions(String challenge, String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(email).orElse(null);
        long userReference = utilisateur != null ? utilisateur.getId() : email.hashCode();

        Map<String, Object> rp = new LinkedHashMap<>();
        rp.put("id", rpId);
        rp.put("name", rpName);

        Map<String, Object> user = new LinkedHashMap<>();
        user.put("id", base64Url(String.valueOf(userReference).getBytes(StandardCharsets.UTF_8)));
        user.put("name", email);
        user.put("displayName", email);

        Map<String, Object> authenticatorSelection = new LinkedHashMap<>();
        authenticatorSelection.put("residentKey", "preferred");
        authenticatorSelection.put("userVerification", "preferred");

        List<Map<String, Object>> excludeCredentials = new ArrayList<>();
        if (utilisateur != null) {
            for (WebAuthnCredential existing : credentialRepository.findByUtilisateur_Id(utilisateur.getId())) {
                Map<String, Object> descriptor = new LinkedHashMap<>();
                descriptor.put("type", "public-key");
                descriptor.put("id", existing.getCredentialId());
                excludeCredentials.add(descriptor);
            }
        }

        Map<String, Object> publicKey = new LinkedHashMap<>();
        publicKey.put("rp", rp);
        publicKey.put("user", user);
        publicKey.put("challenge", challenge);
        publicKey.put("pubKeyCredParams", List.of(
                Map.of("type", "public-key", "alg", -7),
                Map.of("type", "public-key", "alg", -257)
        ));
        publicKey.put("timeout", TIMEOUT_MILLIS);
        publicKey.put("attestation", "none");
        publicKey.put("authenticatorSelection", authenticatorSelection);
        publicKey.put("excludeCredentials", excludeCredentials);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("publicKey", publicKey);
        return result;
    }

    private Map<String, Object> buildAuthenticationOptions(String challenge, String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "USER_NOT_FOUND",
                        "Aucun compte ne correspond a cet email."
                ));

        List<WebAuthnCredential> credentials = credentialRepository.findByUtilisateur_Id(utilisateur.getId());
        if (credentials.isEmpty()) {
            throw new BusinessException(
                    HttpStatus.NOT_FOUND,
                    "WEBAUTHN_NO_CREDENTIAL",
                    "Aucune Passkey n'est enregistree pour ce compte."
            );
        }

        List<Map<String, Object>> allowCredentials = new ArrayList<>();
        for (WebAuthnCredential credential : credentials) {
            Map<String, Object> descriptor = new LinkedHashMap<>();
            descriptor.put("type", "public-key");
            descriptor.put("id", credential.getCredentialId());
            if (credential.getTransports() != null && !credential.getTransports().isBlank()) {
                descriptor.put("transports", Arrays.asList(credential.getTransports().split(",")));
            }
            allowCredentials.add(descriptor);
        }

        Map<String, Object> publicKey = new LinkedHashMap<>();
        publicKey.put("challenge", challenge);
        publicKey.put("rpId", rpId);
        publicKey.put("timeout", TIMEOUT_MILLIS);
        publicKey.put("userVerification", "preferred");
        publicKey.put("allowCredentials", allowCredentials);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("publicKey", publicKey);
        return result;
    }

    private CredentialRecord toCredentialRecord(WebAuthnCredential stored) {
        byte[] attestationObjectBytes = Base64.getUrlDecoder().decode(padBase64Url(stored.getAttestationObjectB64()));
        AttestationObject attestationObject = attestationObjectConverter.convert(attestationObjectBytes);
        return new CredentialRecordImpl(attestationObject, null, null, Collections.emptySet());
    }

    private long extractSignCount(RegistrationData registrationData) {
        try {
            return registrationData.getAttestationObject().getAuthenticatorData().getSignCount();
        } catch (Exception exception) {
            return 0L;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> credentialField(Map<String, Object> credential) {
        Object response = credential.get("response");
        if (response instanceof Map) {
            return (Map<String, Object>) response;
        }
        throw invalidResponse("Reponse WebAuthn incomplete.");
    }

    private WebAuthnChallenge consumeChallenge(WebAuthnDtos.VerifyRequest request, String expectedType) {
        validateOrigin(request.getOrigin());
        WebAuthnChallenge challenge = challengeRepository
                .findByChallengeHash(tokenHashService.hash(request.getChallenge()))
                .orElseThrow(() -> invalidChallenge("Challenge WebAuthn invalide."));

        if (!challenge.getType().equals(expectedType)) {
            throw invalidChallenge("Challenge WebAuthn invalide.");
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
            throw invalidChallenge("Challenge WebAuthn deja consomme.");
        }
        if (challenge.getExpiresAt().isBefore(Instant.now())) {
            throw invalidChallenge("Challenge WebAuthn expire.");
        }

        challenge.setConsumedAt(Instant.now());
        return challenge;
    }

    private String toJson(Map<String, Object> credential) {
        try {
            return objectMapper.writeValueAsString(credential);
        } catch (Exception exception) {
            throw invalidResponse("Reponse WebAuthn illisible.");
        }
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String padBase64Url(String value) {
        int remainder = value.length() % 4;
        if (remainder == 0) {
            return value;
        }
        return value + "=".repeat(4 - remainder);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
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

    private BusinessException invalidChallenge(String message) {
        return new BusinessException(
                HttpStatus.BAD_REQUEST,
                "WEBAUTHN_CHALLENGE_INVALID",
                message
        );
    }

    private BusinessException invalidResponse(String message) {
        return new BusinessException(
                HttpStatus.BAD_REQUEST,
                "WEBAUTHN_RESPONSE_INVALID",
                message
        );
    }
}
