package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.Candidat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidatRepository extends JpaRepository<Candidat, Long> {

    List<Candidat> findByNomContainingIgnoreCase(String nom);

    @Query("SELECT c FROM Candidat c WHERE c.utilisateur.id = :utilisateurId")
    Optional<Candidat> findByUtilisateurId(@Param("utilisateurId") Long utilisateurId);
}
