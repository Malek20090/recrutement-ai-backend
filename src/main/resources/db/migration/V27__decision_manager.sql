-- Fonctionnalité ajoutée : "Décisions manager". Le manager tranche
-- Accepté/Refusé sur les candidatures en entretien ; sa décision est tracée
-- avec un commentaire optionnel et une date, distincts du statut lui-même.
ALTER TABLE candidatures ADD COLUMN commentaire_manager VARCHAR(1000) NULL;
ALTER TABLE candidatures ADD COLUMN date_decision_manager DATETIME NULL;
