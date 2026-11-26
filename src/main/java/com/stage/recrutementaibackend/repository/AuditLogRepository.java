package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByUtilisateurIdOrderByDateActionDesc(Long utilisateurId);

    List<AuditLog> findByDateActionAfter(LocalDateTime depuis);

    /**
     * Fonctionnalité ajoutée (fiche candidat recruteur, onglet Historique) :
     * retrouve les événements d'audit déjà journalisés pour une entité
     * précise (ex. "CANDIDATURE" + id, "ENTRETIEN" + id, "CANDIDAT" + id),
     * utilisé pour reconstituer l'historique complet d'un candidat en
     * combinant ses propres événements et ceux de ses candidatures/entretiens.
     */
    List<AuditLog> findByEntiteAndEntiteId(String entite, Long entiteId);
}
