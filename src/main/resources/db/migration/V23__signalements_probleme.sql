CREATE TABLE signalements_probleme (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL,
    categorie VARCHAR(40) NOT NULL DEFAULT 'AUTRE',
    sujet VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    page_concernee VARCHAR(255) NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'NOUVEAU',
    date_creation DATETIME NULL,
    CONSTRAINT fk_signalement_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id)
);
