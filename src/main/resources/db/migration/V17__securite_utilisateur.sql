-- Admin > Paramètres > Sécurité : trace la date du dernier changement de
-- mot de passe effectué via le nouvel endpoint self-service
-- (POST /api/securite/changer-mot-de-passe). Colonne additive, nullable :
-- reste NULL pour tout compte dont le mot de passe n'a jamais été changé
-- par ce biais (aucune date n'est rétro-remplie ni inventée).
ALTER TABLE utilisateurs
    ADD COLUMN date_dernier_changement_mdp DATETIME NULL;
