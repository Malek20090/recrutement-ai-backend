package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.Offre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OffreRepository extends JpaRepository<Offre, Long> {

    List<Offre> findByTitreContainingIgnoreCase(String titre);

    List<Offre> findByEntrepriseId(Long entrepriseId);

}