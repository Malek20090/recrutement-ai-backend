ALTER TABLE oauth_accounts
    MODIFY COLUMN provider VARCHAR(32) NOT NULL;

ALTER TABLE qr_auth_sessions
    MODIFY COLUMN status VARCHAR(32) NOT NULL;
