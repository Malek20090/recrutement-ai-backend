CREATE TABLE notes_candidat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    candidat_id BIGINT NOT NULL,
    auteur_id BIGINT NULL,
    auteur_nom VARCHAR(150) NULL,
    contenu VARCHAR(2000) NOT NULL,
    date_creation DATETIME NOT NULL,
    date_modification DATETIME NULL,
    CONSTRAINT fk_notes_candidat_candidat FOREIGN KEY (candidat_id) REFERENCES candidats(id)
);

CREATE INDEX idx_notes_candidat_candidat ON notes_candidat (candidat_id);
