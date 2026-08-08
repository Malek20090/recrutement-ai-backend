package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.Candidature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    List<Candidature> findByCandidatId(Long candidatId);

    List<Candidature> findByOffreId(Long offreId);

    List<Candidature> findByStatutContainingIgnoreCase(String statut);
}
