package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Long> {

    Optional<NotificationPreference> findByUtilisateurId(Long utilisateurId);
}
