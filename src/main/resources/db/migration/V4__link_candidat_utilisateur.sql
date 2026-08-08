ALTER TABLE candidats ADD COLUMN utilisateur_id BIGINT NULL;
ALTER TABLE candidats ADD CONSTRAINT uk_candidats_utilisateur_id UNIQUE (utilisateur_id);
ALTER TABLE candidats ADD CONSTRAINT fk_candidats_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs (id);
CREATE INDEX idx_candidats_utilisateur_id ON candidats (utilisateur_id);

-- Link existing candidat rows to matching accounts by email
UPDATE candidats c
JOIN utilisateurs u ON LOWER(u.email) = LOWER(c.email) AND u.role = 'CANDIDAT'
SET c.utilisateur_id = u.id
WHERE c.utilisateur_id IS NULL AND c.email IS NOT NULL;

-- Create a candidat row for every CANDIDAT account that doesn't have one yet
INSERT INTO candidats (nom, prenom, email, telephone, utilisateur_id)
SELECT u.nom, u.prenom, u.email, u.telephone, u.id
FROM utilisateurs u
WHERE u.role = 'CANDIDAT'
  AND NOT EXISTS (SELECT 1 FROM candidats c WHERE c.utilisateur_id = u.id);
