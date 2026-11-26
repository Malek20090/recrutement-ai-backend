package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.Entretien;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntretienRepository extends JpaRepository<Entretien, Long> {

    List<Entretien> findByCandidatureId(Long candidatureId);

    /**
     * Fonctionnalité ajoutée (fiche candidat recruteur, onglet Entretiens) :
     * tous les entretiens d'un candidat, tous statuts et toutes candidatures
     * confondus — traverse la relation Entretien -> Candidature -> Candidat.
     */
    List<Entretien> findByCandidature_CandidatId(Long candidatId);
}
