package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.DocumentCandidat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentCandidatRepository extends JpaRepository<DocumentCandidat, Long> {

    List<DocumentCandidat> findByCandidatIdOrderByDateAjoutDesc(Long candidatId);
}
