CREATE TABLE notification_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL,
    notif_candidature BIT NOT NULL DEFAULT 1,
    notif_candidat BIT NOT NULL DEFAULT 1,
    notif_entretien BIT NOT NULL DEFAULT 1,
    notif_offre BIT NOT NULL DEFAULT 1,
    notif_ia BIT NOT NULL DEFAULT 1,
    notif_systeme BIT NOT NULL DEFAULT 1,
    notif_alerte BIT NOT NULL DEFAULT 1,
    date_creation DATETIME NOT NULL,
    date_modification DATETIME NULL,
    CONSTRAINT uk_notification_preferences_utilisateur UNIQUE (utilisateur_id),
    CONSTRAINT fk_notification_preferences_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id)
);
