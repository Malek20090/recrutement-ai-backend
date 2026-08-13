package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.Entreprise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    Optional<Entreprise> findByNomIgnoreCase(String nom);
}
