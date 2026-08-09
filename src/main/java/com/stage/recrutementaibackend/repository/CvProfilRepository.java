package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.CvProfil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CvProfilRepository extends JpaRepository<CvProfil, Long> {

    @Query("SELECT c FROM CvProfil c WHERE c.utilisateur.id = :utilisateurId")
    Optional<CvProfil> findByUtilisateurId(@Param("utilisateurId") Long utilisateurId);
}
