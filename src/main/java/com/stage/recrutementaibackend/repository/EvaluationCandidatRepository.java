package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.EvaluationCandidat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvaluationCandidatRepository extends JpaRepository<EvaluationCandidat, Long> {

    List<EvaluationCandidat> findByCandidatIdOrderByDateCreationDesc(Long candidatId);
}
