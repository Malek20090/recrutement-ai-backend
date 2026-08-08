package com.stage.recrutementaibackend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stage.recrutementaibackend.entity.Utilisateur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class JwtService {

    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final ObjectMapper objectMapper;
    private final byte[] secret;
    private final long accessExpirationMillis;

    public JwtService(
            ObjectMapper objectMapper,
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-expiration}") long accessExpirationMillis
    ) {
        this.objectMapper = objectMapper;
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.accessExpirationMillis = accessExpirationMillis;
    }

    public String generateAccessToken(Utilisateur utilisateur) {
        Instant now = Instant.now();
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", utilisateur.getId().toString());
        payload.put("email", utilisateur.getEmail());
        payload.put("role", utilisateur.getRole().name());
        payload.put("iat", now.getEpochSecond());
        payload.put("exp", now.plusMillis(accessExpirationMillis).getEpochSecond());

        return sign(header, payload);
    }

    public Map<String, Object> verify(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new IllegalArgumentException("JWT invalide.");
            }
            String signingInput = parts[0] + "." + parts[1];
            String expectedSignature = hmac(signingInput);
            if (!MessageDigestTiming.safeEquals(expectedSignature, parts[2])) {
                throw new IllegalArgumentException("Signature JWT invalide.");
            }

            Map<String, Object> payload = objectMapper.readValue(
                    URL_DECODER.decode(parts[1]),
                    new TypeReference<>() {
                    }
            );
            Number exp = (Number) payload.get("exp");
            if (exp == null || Instant.ofEpochSecond(exp.longValue()).isBefore(Instant.now())) {
                throw new IllegalArgumentException("JWT expire.");
            }
            return payload;
        } catch (Exception exception) {
            throw new IllegalArgumentException("JWT invalide.", exception);
        }
    }

    private String sign(
            Map<String, Object> header,
            Map<String, Object> payload
    ) {
        try {
            String encodedHeader = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(header));
            String encodedPayload = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(payload));
            String signingInput = encodedHeader + "." + encodedPayload;
            return signingInput + "." + hmac(signingInput);
        } catch (Exception exception) {
            throw new IllegalStateException("Impossible de generer le JWT.", exception);
        }
    }

    private String hmac(String input) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return URL_ENCODER.encodeToString(mac.doFinal(input.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Impossible de signer le JWT.", exception);
        }
    }

    private static final class MessageDigestTiming {
        private MessageDigestTiming() {
        }

        static boolean safeEquals(String left, String right) {
            byte[] leftBytes = left.getBytes(StandardCharsets.UTF_8);
            byte[] rightBytes = right.getBytes(StandardCharsets.UTF_8);
            if (leftBytes.length != rightBytes.length) {
                return false;
            }
            int result = 0;
            for (int i = 0; i < leftBytes.length; i++) {
                result |= leftBytes[i] ^ rightBytes[i];
            }
            return result == 0;
        }
    }
}
