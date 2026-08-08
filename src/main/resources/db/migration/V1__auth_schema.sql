CREATE TABLE IF NOT EXISTS utilisateurs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nom VARCHAR(255),
    prenom VARCHAR(255),
    email VARCHAR(255) NOT NULL,
    telephone VARCHAR(255),
    mot_de_passe VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    actif BIT NOT NULL,
    date_creation DATETIME(6),
    date_modification DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_utilisateurs_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(128) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    revoked_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_refresh_tokens_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES utilisateurs (id)
);
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens (expires_at);

CREATE TABLE IF NOT EXISTS oauth_accounts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    provider VARCHAR(32) NOT NULL,
    provider_user_id VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    avatar_url VARCHAR(1000),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_oauth_provider_user UNIQUE (provider, provider_user_id),
    CONSTRAINT fk_oauth_accounts_user FOREIGN KEY (user_id) REFERENCES utilisateurs (id)
);
CREATE INDEX idx_oauth_accounts_user_id ON oauth_accounts (user_id);

CREATE TABLE IF NOT EXISTS oauth_temporary_codes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    code_hash VARCHAR(128) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    consumed_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_oauth_temporary_codes_hash UNIQUE (code_hash),
    CONSTRAINT fk_oauth_temp_codes_user FOREIGN KEY (user_id) REFERENCES utilisateurs (id)
);
CREATE INDEX idx_oauth_temp_codes_hash ON oauth_temporary_codes (code_hash);
CREATE INDEX idx_oauth_temp_codes_expires_at ON oauth_temporary_codes (expires_at);

CREATE TABLE IF NOT EXISTS qr_auth_sessions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    session_id VARCHAR(80) NOT NULL,
    token_hash VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    approved_at DATETIME(6),
    approved_by BIGINT,
    consumed_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_qr_auth_sessions_session_id UNIQUE (session_id),
    CONSTRAINT fk_qr_auth_sessions_approved_by FOREIGN KEY (approved_by) REFERENCES utilisateurs (id)
);
CREATE INDEX idx_qr_auth_sessions_session_id ON qr_auth_sessions (session_id);
CREATE INDEX idx_qr_auth_sessions_expires_at ON qr_auth_sessions (expires_at);

CREATE TABLE IF NOT EXISTS webauthn_credentials (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    credential_id VARCHAR(1024) NOT NULL,
    public_key TEXT NOT NULL,
    sign_count BIGINT NOT NULL,
    transports VARCHAR(512),
    created_at DATETIME(6) NOT NULL,
    last_used_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_webauthn_credential_id UNIQUE (credential_id),
    CONSTRAINT fk_webauthn_credentials_user FOREIGN KEY (user_id) REFERENCES utilisateurs (id)
);
CREATE INDEX idx_webauthn_credentials_user_id ON webauthn_credentials (user_id);

CREATE TABLE IF NOT EXISTS webauthn_challenges (
    id BIGINT NOT NULL AUTO_INCREMENT,
    challenge_hash VARCHAR(128) NOT NULL,
    type VARCHAR(32) NOT NULL,
    email VARCHAR(255) NOT NULL,
    origin VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    consumed_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_webauthn_challenges_hash UNIQUE (challenge_hash)
);
CREATE INDEX idx_webauthn_challenges_challenge_hash ON webauthn_challenges (challenge_hash);
CREATE INDEX idx_webauthn_challenges_expires_at ON webauthn_challenges (expires_at);
