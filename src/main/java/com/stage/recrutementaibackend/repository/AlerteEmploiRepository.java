package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.AlerteEmploi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlerteEmploiRepository extends JpaRepository<AlerteEmploi, Long> {

    List<AlerteEmploi> findByCandidatIdOrderByDateCreationDesc(Long candidatId);
}
