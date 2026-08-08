CREATE DATABASE IF NOT EXISTS recrutement_ai;

CREATE USER IF NOT EXISTS 'recrutement_ai'@'localhost'
IDENTIFIED BY 'recrutement_ai';

CREATE USER IF NOT EXISTS 'recrutement_ai'@'127.0.0.1'
IDENTIFIED BY 'recrutement_ai';

GRANT ALL PRIVILEGES ON recrutement_ai.* TO 'recrutement_ai'@'localhost';
GRANT ALL PRIVILEGES ON recrutement_ai.* TO 'recrutement_ai'@'127.0.0.1';

FLUSH PRIVILEGES;
