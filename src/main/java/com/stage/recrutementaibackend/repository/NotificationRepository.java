package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.Notification;
import com.stage.recrutementaibackend.entity.NotificationPriority;
import com.stage.recrutementaibackend.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByDestinataireId(Long destinataireId);

    long countByDestinataireIdAndReadFalse(Long destinataireId);

    long countByDestinataireIdAndCreatedAtGreaterThanEqual(Long destinataireId, LocalDateTime depuis);

    long countByDestinataireIdAndReadFalseAndPriorityIn(Long destinataireId, Collection<NotificationPriority> priorities);

    long countByDestinataireIdAndReadFalseAndType(Long destinataireId, NotificationType type);

    boolean existsByEventKey(String eventKey);

    Optional<Notification> findByEventKey(String eventKey);
}
