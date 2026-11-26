-- Admin > Paramètres > Intégrations > Clés API développeur.
--
-- La clé en clair n'est JAMAIS stockée : seul son empreinte SHA-256 (hash,
-- recherche en O(1) lors de l'authentification par clé) est conservée,
-- ainsi qu'un préfixe court (prefixe) affiché à l'utilisateur pour qu'il
-- reconnaisse sa clé dans la liste sans jamais revoir le secret complet.
CREATE TABLE cles_api (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL,
    nom VARCHAR(100) NOT NULL,
    prefixe VARCHAR(20) NOT NULL,
    hash VARCHAR(64) NOT NULL,
    date_creation DATETIME NOT NULL,
    date_derniere_utilisation DATETIME NULL,
    actif BIT NOT NULL DEFAULT 1,
    CONSTRAINT fk_cles_api_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id)
);

CREATE UNIQUE INDEX idx_cles_api_hash ON cles_api (hash);
CREATE INDEX idx_cles_api_utilisateur ON cles_api (utilisateur_id);
