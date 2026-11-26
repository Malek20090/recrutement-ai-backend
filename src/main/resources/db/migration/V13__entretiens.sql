CREATE TABLE entretiens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    candidature_id BIGINT NOT NULL,
    recruteur_id BIGINT NULL,
    date_entretien VARCHAR(20) NOT NULL,
    heure_debut VARCHAR(10) NULL,
    heure_fin VARCHAR(10) NULL,
    type VARCHAR(50) NULL,
    lieu_ou_outil VARCHAR(255) NULL,
    statut VARCHAR(50) NOT NULL DEFAULT 'A_VENIR',
    notes TEXT NULL,
    created_at DATETIME NULL,
    CONSTRAINT fk_entretien_candidature FOREIGN KEY (candidature_id) REFERENCES candidatures(id)
);
