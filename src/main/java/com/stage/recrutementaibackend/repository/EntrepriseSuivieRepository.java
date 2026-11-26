package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.EntrepriseSuivie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EntrepriseSuivieRepository extends JpaRepository<EntrepriseSuivie, Long> {

    List<EntrepriseSuivie> findByCandidatId(Long candidatId);

    Optional<EntrepriseSuivie> findByCandidatIdAndEntrepriseId(Long candidatId, Long entrepriseId);

    void deleteByCandidatIdAndEntrepriseId(Long candidatId, Long entrepriseId);
}
