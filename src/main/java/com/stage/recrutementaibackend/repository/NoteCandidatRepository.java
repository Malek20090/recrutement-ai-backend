package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.NoteCandidat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteCandidatRepository extends JpaRepository<NoteCandidat, Long> {

    List<NoteCandidat> findByCandidatIdOrderByDateCreationDesc(Long candidatId);
}
