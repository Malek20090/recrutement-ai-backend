CREATE TABLE alertes_emploi (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    candidat_id BIGINT NOT NULL,
    mot_cle VARCHAR(255) NULL,
    localisation VARCHAR(255) NULL,
    type_contrat VARCHAR(50) NULL,
    teletravail BOOLEAN NOT NULL DEFAULT FALSE,
    frequence VARCHAR(30) NOT NULL DEFAULT 'QUOTIDIENNE',
    date_creation DATETIME NULL,
    CONSTRAINT fk_alerte_candidat FOREIGN KEY (candidat_id) REFERENCES candidats(id)
);
