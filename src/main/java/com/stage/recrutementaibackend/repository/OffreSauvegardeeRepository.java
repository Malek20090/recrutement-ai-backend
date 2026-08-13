package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.OffreSauvegardee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OffreSauvegardeeRepository extends JpaRepository<OffreSauvegardee, Long> {

    List<OffreSauvegardee> findByCandidatId(Long candidatId);

    Optional<OffreSauvegardee> findByCandidatIdAndOffreId(Long candidatId, Long offreId);

    void deleteByCandidatIdAndOffreId(Long candidatId, Long offreId);
}
