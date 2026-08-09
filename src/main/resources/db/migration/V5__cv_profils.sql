CREATE TABLE IF NOT EXISTS cv_profils (
    id BIGINT NOT NULL AUTO_INCREMENT,
    utilisateur_id BIGINT NOT NULL,
    titre_professionnel VARCHAR(255),
    localisation VARCHAR(255),
    date_naissance DATE,
    linkedin VARCHAR(500),
    github VARCHAR(500),
    a_propos TEXT,
    photo_data_url LONGTEXT,
    experiences_json LONGTEXT,
    formations_json LONGTEXT,
    competences_json LONGTEXT,
    projets_json LONGTEXT,
    langues_json LONGTEXT,
    PRIMARY KEY (id),
    CONSTRAINT uk_cv_profils_utilisateur_id UNIQUE (utilisateur_id),
    CONSTRAINT fk_cv_profils_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs (id)
);
