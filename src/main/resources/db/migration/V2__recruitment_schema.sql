CREATE TABLE IF NOT EXISTS candidats (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nom VARCHAR(255),
    prenom VARCHAR(255),
    email VARCHAR(255),
    telephone VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS offres (
    id BIGINT NOT NULL AUTO_INCREMENT,
    titre VARCHAR(255),
    description VARCHAR(1000),
    entreprise VARCHAR(255),
    ville VARCHAR(255),
    salaire DOUBLE,
    date_publication VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS candidatures (
    id BIGINT NOT NULL AUTO_INCREMENT,
    candidat_id BIGINT,
    offre_id BIGINT,
    date_candidature VARCHAR(255),
    statut VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT fk_candidatures_candidat FOREIGN KEY (candidat_id) REFERENCES candidats (id),
    CONSTRAINT fk_candidatures_offre FOREIGN KEY (offre_id) REFERENCES offres (id)
);

CREATE INDEX idx_candidatures_candidat_id ON candidatures (candidat_id);
CREATE INDEX idx_candidatures_offre_id ON candidatures (offre_id);
