ALTER TABLE entreprises
    ADD COLUMN technologies_json LONGTEXT NULL,
    ADD COLUMN linkedin_url VARCHAR(500) NULL,
    ADD COLUMN facebook_url VARCHAR(500) NULL,
    ADD COLUMN instagram_url VARCHAR(500) NULL,
    ADD COLUMN twitter_url VARCHAR(500) NULL,
    ADD COLUMN employee_count INT NULL,
    ADD COLUMN cover_image_url VARCHAR(500) NULL,
    ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN verified BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN created_at DATETIME NULL;

UPDATE entreprises SET created_at = NOW() WHERE created_at IS NULL;

CREATE TABLE entreprises_suivies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    candidat_id BIGINT NOT NULL,
    entreprise_id BIGINT NOT NULL,
    CONSTRAINT uq_entreprise_suivie UNIQUE (candidat_id, entreprise_id)
);
