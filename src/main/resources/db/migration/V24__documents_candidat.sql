CREATE TABLE documents_candidat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    candidat_id BIGINT NOT NULL,
    categorie VARCHAR(40) NOT NULL DEFAULT 'AUTRE',
    nom_original VARCHAR(255) NOT NULL,
    nom_fichier VARCHAR(255) NOT NULL,
    url VARCHAR(500) NOT NULL,
    type_mime VARCHAR(100) NULL,
    taille_octets BIGINT NOT NULL DEFAULT 0,
    date_ajout DATETIME NULL,
    CONSTRAINT fk_document_candidat FOREIGN KEY (candidat_id) REFERENCES candidats(id)
);
