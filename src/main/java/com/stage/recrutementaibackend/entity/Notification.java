package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * Notification adressée à un utilisateur connecté (recruteur, manager ou
 * candidat selon son rôle). Peut être créée manuellement (Phase 1) ou
 * automatiquement par les règles métier / l'IA (Phase 2+, voir
 * NotificationService.creerSiAbsent et le champ eventKey ci-dessous).
 */
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30, columnDefinition = "varchar(30)")
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
    private NotificationPriority priority = NotificationPriority.NORMAL;

    /**
     * Nommée explicitement "is_read" en base : "read" est un mot réservé
     * MySQL (utilisé par LOCK TABLES ... READ) et provoquerait une erreur
     * de syntaxe SQL sur toutes les requêtes dérivées de ce champ
     * (countByDestinataireIdAndReadFalse, etc.) s'il restait tel quel.
     */
    @Column(name = "is_read", nullable = false)
    private boolean read = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * Destinataire de la notification = id de l'Utilisateur connecté
     * (recruteur, manager ou candidat). Toutes les requêtes du service
     * sont filtrées par cet id : un utilisateur ne peut jamais lire ou
     * modifier les notifications d'un autre (voir NotificationService).
     */
    @Column(name = "destinataire_id", nullable = false)
    private Long destinataireId;

    @Column(name = "candidat_id")
    private Long candidatId;

    @Column(name = "candidature_id")
    private Long candidatureId;

    @Column(name = "offre_id")
    private Long offreId;

    @Column(name = "entretien_id")
    private Long entretienId;

    /**
     * Route Angular relative (ex: "/recruteur/candidats/12") à ouvrir
     * quand le recruteur clique sur la notification.
     */
    @Column(name = "action_url", length = 300)
    private String actionUrl;

    /**
     * true si la notification a été générée par une règle IA (score de
     * compatibilité élevé, résumé, etc.) plutôt que par un événement
     * métier "brut". Permet de distinguer les deux dans l'interface.
     */
    @Column(name = "ai_generated", nullable = false)
    private boolean aiGenerated = false;

    /**
     * Clé technique unique utilisée pour éviter les doublons lors des
     * recalculs (ex: "AI_SCORE_HIGH_123_45"). Null pour les notifications
     * créées manuellement / sans risque de duplication.
     */
    @Column(name = "event_key", unique = true, length = 150)
    private String eventKey;

    public Notification() {
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (priority == null) {
            priority = NotificationPriority.NORMAL;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public NotificationPriority getPriority() {
        return priority;
    }

    public void setPriority(NotificationPriority priority) {
        this.priority = priority;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getDestinataireId() {
        return destinataireId;
    }

    public void setDestinataireId(Long destinataireId) {
        this.destinataireId = destinataireId;
    }

    public Long getCandidatId() {
        return candidatId;
    }

    public void setCandidatId(Long candidatId) {
        this.candidatId = candidatId;
    }

    public Long getCandidatureId() {
        return candidatureId;
    }

    public void setCandidatureId(Long candidatureId) {
        this.candidatureId = candidatureId;
    }

    public Long getOffreId() {
        return offreId;
    }

    public void setOffreId(Long offreId) {
        this.offreId = offreId;
    }

    public Long getEntretienId() {
        return entretienId;
    }

    public void setEntretienId(Long entretienId) {
        this.entretienId = entretienId;
    }

    public String getActionUrl() {
        return actionUrl;
    }

    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }

    public boolean isAiGenerated() {
        return aiGenerated;
    }

    public void setAiGenerated(boolean aiGenerated) {
        this.aiGenerated = aiGenerated;
    }

    public String getEventKey() {
        return eventKey;
    }

    public void setEventKey(String eventKey) {
        this.eventKey = eventKey;
    }
}
