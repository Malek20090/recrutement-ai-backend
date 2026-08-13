CREATE TABLE entreprises (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(255),
    logo_url VARCHAR(500),
    secteur VARCHAR(255),
    site_web VARCHAR(500),
    localisation VARCHAR(255),
    description TEXT,
    taille VARCHAR(100),
    annee_creation INT
);

ALTER TABLE offres
    ADD COLUMN entreprise_id BIGINT NULL,
    ADD COLUMN type_contrat VARCHAR(50) NULL,
    ADD COLUMN mode_travail VARCHAR(50) NULL,
    ADD COLUMN niveau_experience VARCHAR(100) NULL,
    ADD COLUMN experience_min_annees INT NULL,
    ADD COLUMN niveau_etudes VARCHAR(100) NULL,
    ADD COLUMN responsabilites_json LONGTEXT NULL,
    ADD COLUMN prerequis_json LONGTEXT NULL,
    ADD COLUMN competences_obligatoires_json LONGTEXT NULL,
    ADD COLUMN competences_souhaitees_json LONGTEXT NULL,
    ADD COLUMN langues_requises_json LONGTEXT NULL,
    ADD COLUMN avantages_json LONGTEXT NULL,
    ADD COLUMN salaire_min DOUBLE NULL,
    ADD COLUMN salaire_max DOUBLE NULL,
    ADD COLUMN date_expiration VARCHAR(50) NULL,
    ADD COLUMN reference VARCHAR(100) NULL,
    ADD COLUMN statut VARCHAR(30) NULL;

ALTER TABLE offres
    ADD CONSTRAINT fk_offre_entreprise FOREIGN KEY (entreprise_id) REFERENCES entreprises(id);

CREATE TABLE offres_sauvegardees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    candidat_id BIGINT NOT NULL,
    offre_id BIGINT NOT NULL,
    UNIQUE KEY uk_candidat_offre (candidat_id, offre_id)
);

ALTER TABLE candidatures
    ADD COLUMN message TEXT NULL;
