package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "webauthn_credentials",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_webauthn_credential_id", columnNames = "credential_id")
        },
        indexes = {
                @Index(name = "idx_webauthn_credentials_user_id", columnList = "user_id")
        }
)
public class WebAuthnCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private Utilisateur utilisateur;

    @Column(name = "credential_id", nullable = false, length = 1024)
    private String credentialId;

    @Lob
    @Column(name = "public_key", nullable = false)
    private String publicKey;

    @Column(name = "sign_count", nullable = false)
    private long signCount;

    @Column(length = 512)
    private String transports;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
