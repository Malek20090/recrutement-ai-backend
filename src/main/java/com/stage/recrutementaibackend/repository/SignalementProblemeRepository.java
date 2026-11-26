package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.SignalementProbleme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SignalementProblemeRepository extends JpaRepository<SignalementProbleme, Long> {

    List<SignalementProbleme> findByUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);
}
