-- Historique de connexion (succès et échecs) : base de la détection
-- d'activité inhabituelle. Aucune IP en clair n'est stockée (uniquement un
-- hash) et aucune géolocalisation précise n'est effectuée.
CREATE TABLE login_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id BIGINT NULL,
    email_tentative VARCHAR(255) NULL,
    succes BIT NOT NULL,
    motif_echec VARCHAR(100) NULL,
    ip_hash VARCHAR(64) NULL,
    appareil VARCHAR(150) NULL,
    date_connexion DATETIME NOT NULL,
    CONSTRAINT fk_login_history_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id)
);

CREATE INDEX idx_login_history_utilisateur ON login_history (utilisateur_id);
CREATE INDEX idx_login_history_date ON login_history (date_connexion);

-- Journal d'audit des actions sensibles (candidatures, entretiens...),
-- utilisé pour le classement des recruteurs et la détection d'anomalies
-- (volume d'actions inhabituel, suppressions en série, actions à des
-- heures inhabituelles).
CREATE TABLE audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id BIGINT NULL,
    action VARCHAR(100) NOT NULL,
    entite VARCHAR(100) NULL,
    entite_id BIGINT NULL,
    details VARCHAR(500) NULL,
    date_action DATETIME NOT NULL,
    CONSTRAINT fk_audit_log_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id)
);

CREATE INDEX idx_audit_log_utilisateur ON audit_log (utilisateur_id);
CREATE INDEX idx_audit_log_date ON audit_log (date_action);

-- Colonne additive, nullable, jamais rétro-remplie : ne sert qu'à tracer,
-- à partir de maintenant, quel recruteur a traité une candidature (utilisée
-- par le classement des recruteurs).
ALTER TABLE candidatures
    ADD COLUMN traite_par_id BIGINT NULL;
