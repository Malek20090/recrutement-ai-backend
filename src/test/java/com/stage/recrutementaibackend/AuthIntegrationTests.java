package com.stage.recrutementaibackend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stage.recrutementaibackend.dto.QrAuthDtos;
import com.stage.recrutementaibackend.dto.WebAuthnDtos;
import com.stage.recrutementaibackend.entity.*;
import com.stage.recrutementaibackend.repository.OAuthTemporaryCodeRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import com.stage.recrutementaibackend.repository.WebAuthnChallengeRepository;
import com.stage.recrutementaibackend.service.OAuthService;
import com.stage.recrutementaibackend.service.QrAuthService;
import com.stage.recrutementaibackend.service.TokenHashService;
import com.stage.recrutementaibackend.service.WebAuthnService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private OAuthService oAuthService;

    @Autowired
    private OAuthTemporaryCodeRepository temporaryCodeRepository;

    @Autowired
    private QrAuthService qrAuthService;

    @Autowired
    private WebAuthnService webAuthnService;

    @Autowired
    private WebAuthnChallengeRepository webAuthnChallengeRepository;

    @Autowired
    private TokenHashService tokenHashService;

    @Test
    void registerValidCreatesUserWithHashedPassword() throws Exception {
        String email = uniqueEmail();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "firstName", "Malek",
                                "lastName", "Test",
                                "email", email.toUpperCase(),
                                "phone", "+33123456789",
                                "password", "Password1",
                                "confirmPassword", "Password1",
                                "role", "CANDIDATE",
                                "captchaToken", "test-captcha",
                                "acceptTerms", true
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("CANDIDAT"));

        Utilisateur saved = utilisateurRepository.findByEmailIgnoreCase(email).orElseThrow();
        assertThat(saved.getMotDePasse()).isNotEqualTo("Password1");
        assertThat(saved.getMotDePasse()).startsWith("$2");
    }

    @Test
    void registerRejectsDuplicateEmailPasswordMismatchAdminRoleAndTerms() throws Exception {
        String email = uniqueEmail();
        register(email, "CANDIDAT", "Password1", "Password1", true)
                .andExpect(status().isCreated());

        register(email, "CANDIDAT", "Password1", "Password1", true)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        register(uniqueEmail(), "CANDIDAT", "Password1", "Password2", true)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("PASSWORD_MISMATCH"));

        register(uniqueEmail(), "ADMIN", "Password1", "Password1", true)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("ROLE_FORBIDDEN"));

        register(uniqueEmail(), "CANDIDAT", "Password1", "Password1", false)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void loginValidWrongPasswordAndUnknownAccount() throws Exception {
        String email = uniqueEmail();
        register(email, "RECRUITER", "Password1", "Password1", true)
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "password", "Password1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "password", "BadPassword1"))))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", uniqueEmail(), "password", "Password1"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void oauthCreatesUserAndRejectsConsumedOrExpiredCode() {
        OAuth2User googleUser = new DefaultOAuth2User(
                java.util.List.of(),
                Map.of(
                        "sub", "google-" + UUID.randomUUID(),
                        "email", uniqueEmail(),
                        "email_verified", true,
                        "given_name", "Google",
                        "family_name", "User"
                ),
                "sub"
        );

        String code = oAuthService.handleOAuthSuccess("google", googleUser);
        assertThat(oAuthService.exchange(code).getAccessToken()).isNotBlank();
        assertThatThrownBy(() -> oAuthService.exchange(code))
                .hasMessageContaining("Code OAuth deja consomme");

        String expiredCode = oAuthService.handleOAuthSuccess("google", googleUser);
        OAuthTemporaryCode stored = temporaryCodeRepository.findByCodeHash(tokenHashService.hash(expiredCode))
                .orElseThrow();
        stored.setExpiresAt(Instant.now().minusSeconds(1));
        temporaryCodeRepository.save(stored);
        assertThatThrownBy(() -> oAuthService.exchange(expiredCode))
                .hasMessageContaining("Code OAuth expire");
    }

    @Test
    void qrCreateApproveExchangeAndRejectDoubleUse() throws Exception {
        String email = uniqueEmail();
        register(email, "CANDIDAT", "Password1", "Password1", true)
                .andExpect(status().isCreated());
        Utilisateur user = utilisateurRepository.findByEmailIgnoreCase(email).orElseThrow();

        QrAuthDtos.SessionResponse created = qrAuthService.createSession();
        String token = queryParam(created.getQrCodeUrl(), "token");

        assertThat(qrAuthService.getStatus(created.getSessionId()).getStatus())
                .isEqualTo(QrAuthStatus.PENDING);
        qrAuthService.approve(created.getSessionId(), token, user.getId().toString());
        assertThat(qrAuthService.exchange(created.getSessionId(), token).getAccessToken()).isNotBlank();
        assertThatThrownBy(() -> qrAuthService.exchange(created.getSessionId(), token))
                .hasMessageContaining("La session QR n'est pas approuvee");
    }

    @Test
    void webauthnCreatesChallengeRejectsInvalidOriginExpiredAndInvalidResponse() {
        WebAuthnDtos.OptionsRequest request = new WebAuthnDtos.OptionsRequest();
        request.setEmail(uniqueEmail());
        request.setOrigin("http://localhost:4202");

        WebAuthnDtos.OptionsResponse options = webAuthnService.createOptions(request, "REGISTER");
        assertThat(options.getChallenge()).isNotBlank();

        WebAuthnDtos.VerifyRequest invalidResponse = new WebAuthnDtos.VerifyRequest();
        invalidResponse.setChallenge(options.getChallenge());
        invalidResponse.setOrigin("http://localhost:4202");
        invalidResponse.setCredential(Map.of("id", "invalid"));
        assertThatThrownBy(() -> webAuthnService.verify(invalidResponse, "REGISTER"))
                .hasMessageContaining("cryptographiquement");

        WebAuthnDtos.OptionsRequest badOrigin = new WebAuthnDtos.OptionsRequest();
        badOrigin.setEmail(uniqueEmail());
        badOrigin.setOrigin("http://evil.local");
        assertThatThrownBy(() -> webAuthnService.createOptions(badOrigin, "REGISTER"))
                .hasMessageContaining("origine WebAuthn");

        WebAuthnDtos.OptionsResponse expired = webAuthnService.createOptions(request, "AUTHENTICATE");
        WebAuthnChallenge challenge = webAuthnChallengeRepository
                .findByChallengeHash(tokenHashService.hash(expired.getChallenge()))
                .orElseThrow();
        challenge.setExpiresAt(Instant.now().minusSeconds(1));
        webAuthnChallengeRepository.save(challenge);

        WebAuthnDtos.VerifyRequest expiredRequest = new WebAuthnDtos.VerifyRequest();
        expiredRequest.setChallenge(expired.getChallenge());
        expiredRequest.setOrigin("http://localhost:4202");
        assertThatThrownBy(() -> webAuthnService.verify(expiredRequest, "AUTHENTICATE"))
                .hasMessageContaining("expire");
    }

    @Test
    void securityRegisterPublicPrivateBlockedAndCorsAllowed() throws Exception {
        mockMvc.perform(options("/api/auth/register")
                        .header("Origin", "http://localhost:4202")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4202"));

        mockMvc.perform(get("/api/utilisateurs"))
                .andExpect(status().isUnauthorized());

        register(uniqueEmail(), "CANDIDAT", "Password1", "Password1", true)
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/utilisateurs")
                        .with(user("1").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    /**
     * Régression pour la faille corrigée le 09/09/2026 : avant l'ajout de
     * @EnableMethodSecurity + @PreAuthorize, n'importe quel utilisateur
     * authentifié (même un CANDIDAT) pouvait appeler ces endpoints réservés
     * au staff — y compris /api/utilisateurs/{id}/role, qui permettait à un
     * candidat de se promouvoir lui-même ADMIN.
     */
    @Test
    void roleBasedAccessControlBlocksCandidatFromStaffEndpoints() throws Exception {
        mockMvc.perform(get("/api/utilisateurs")
                        .with(user("1").roles("CANDIDAT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/utilisateurs/1/role")
                        .with(user("1").roles("CANDIDAT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("role", "ADMIN"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/candidats")
                        .with(user("1").roles("CANDIDAT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/candidatures")
                        .with(user("1").roles("CANDIDAT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/offres")
                        .with(user("1").roles("CANDIDAT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/candidatures")
                        .with(user("1").roles("RECRUTEUR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/candidatures")
                        .with(user("1").roles("RECRUTEUR")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/candidatures")
                        .with(user("1").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    private org.springframework.test.web.servlet.ResultActions register(
            String email,
            String role,
            String password,
            String confirmPassword,
            boolean acceptTerms
    ) throws Exception {
        return mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of(
                        "firstName", "Test",
                        "lastName", "User",
                        "email", email,
                        "password", password,
                        "confirmPassword", confirmPassword,
                        "role", role,
                        "captchaToken", "test-captcha",
                        "acceptTerms", acceptTerms
                ))));
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    private String queryParam(
            String url,
            String name
    ) {
        String query = URI.create(url).getQuery();
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2 && parts[0].equals(name)) {
                return URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
            }
        }
        throw new IllegalArgumentException("Parametre absent: " + name);
    }
}
