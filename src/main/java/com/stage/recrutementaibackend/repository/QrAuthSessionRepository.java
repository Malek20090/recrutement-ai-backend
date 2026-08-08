package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.QrAuthSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QrAuthSessionRepository extends JpaRepository<QrAuthSession, Long> {

    Optional<QrAuthSession> findBySessionId(String sessionId);
}
