package com.stage.recrutementaibackend.entity;

/**
 * Niveau d'importance d'une notification. NORMAL par défaut ;
 * IMPORTANT / URGENT sont utilisés par les règles déterministes
 * (score IA élevé, entretien proche, etc.) — voir NotificationService.
 */
public enum NotificationPriority {
    NORMAL,
    IMPORTANT,
    URGENT
}
