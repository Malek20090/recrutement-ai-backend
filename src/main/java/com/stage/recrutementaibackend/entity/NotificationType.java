package com.stage.recrutementaibackend.entity;

/**
 * Catégorie métier d'une notification. Utilisée pour le filtrage
 * (?type=...) et pour choisir l'icône / l'action côté frontend.
 */
public enum NotificationType {
    CANDIDATURE,
    CANDIDAT,
    ENTRETIEN,
    OFFRE,
    IA,
    SYSTEME,
    ALERTE
}
