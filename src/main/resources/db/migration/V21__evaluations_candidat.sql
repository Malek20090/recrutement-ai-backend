CREATE TABLE evaluations_candidat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    candidat_id BIGINT NOT NULL,
    evaluateur_id BIGINT NULL,
    evaluateur_nom VARCHAR(150) NULL,
    competences_techniques INT NOT NULL,
    communication INT NOT NULL,
    experience INT NOT NULL,
    motivation INT NOT NULL,
    adequation_poste INT NOT NULL,
    commentaire VARCHAR(2000) NULL,
    date_creation DATETIME NOT NULL,
    CONSTRAINT fk_evaluations_candidat_candidat FOREIGN KEY (candidat_id) REFERENCES candidats(id)
);

CREATE INDEX idx_evaluations_candidat_candidat ON evaluations_candidat (candidat_id);
