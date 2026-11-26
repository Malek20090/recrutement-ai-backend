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

    /**
     * Identifiant de la credential WebAuthn (Base64Url), tel que renvoye par
     * l'authentificateur (champ "id"/"rawId" de la reponse navigateur).
     */
    @Column(name = "credential_id", nullable = false, length = 1024)
    private String credentialId;

    /**
     * AttestationObject brut de l'enregistrement (CBOR), encode en Base64Url
     * exactement comme recu du navigateur. Reconstruit en objet
     * AttestationObject via AttestationObjectConverter a chaque
     * authentification (voir WebAuthnService) plutot que d'etre desserialise
     * en un CredentialRecordImpl persiste, qui n'est pas (de)serialisable
     * directement par webauthn4j (cf. GitHub webauthn4j/webauthn4j#923).
     * Reutilise la colonne "public_key" existante (aucune migration requise).
     */
    @Lob
    @Column(name = "public_key", nullable = false)
    private String attestationObjectB64;

    @Column(name = "sign_count", nullable = false)
    private long signCount;

    /**
     * Transports declares par le navigateur au moment de l'enregistrement
     * (ex : "internal,hybrid"), a titre informatif uniquement.
     */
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

    public Long getId() {
        return id;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public String getCredentialId() {
        return credentialId;
    }

    public void setCredentialId(String credentialId) {
        this.credentialId = credentialId;
    }

    public String getAttestationObjectB64() {
        return attestationObjectB64;
    }

    public void setAttestationObjectB64(String attestationObjectB64) {
        this.attestationObjectB64 = attestationObjectB64;
    }

    public long getSignCount() {
        return signCount;
    }

    public void setSignCount(long signCount) {
        this.signCount = signCount;
    }

    public String getTransports() {
        return transports;
    }

    public void setTransports(String transports) {
        this.transports = transports;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(Instant lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }
}
