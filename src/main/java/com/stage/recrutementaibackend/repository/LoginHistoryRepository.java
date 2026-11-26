package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.LoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {

    List<LoginHistory> findByUtilisateurIdOrderByDateConnexionDesc(Long utilisateurId);

    List<LoginHistory> findByDateConnexionAfter(LocalDateTime depuis);
}
