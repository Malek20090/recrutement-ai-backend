CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    message VARCHAR(1000) NULL,
    type VARCHAR(30) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    is_read BIT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL,
    destinataire_id BIGINT NOT NULL,
    candidat_id BIGINT NULL,
    candidature_id BIGINT NULL,
    offre_id BIGINT NULL,
    entretien_id BIGINT NULL,
    action_url VARCHAR(300) NULL,
    ai_generated BIT NOT NULL DEFAULT 0,
    event_key VARCHAR(150) NULL,
    CONSTRAINT uk_notifications_event_key UNIQUE (event_key),
    CONSTRAINT fk_notification_destinataire FOREIGN KEY (destinataire_id) REFERENCES utilisateurs(id)
);

CREATE INDEX idx_notifications_destinataire_read ON notifications (destinataire_id, is_read);
CREATE INDEX idx_notifications_destinataire_created ON notifications (destinataire_id, created_at);
