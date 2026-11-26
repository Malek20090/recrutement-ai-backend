package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.Candidature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    List<Candidature> findByCandidatId(Long candidatId);

    List<Candidature> findByOffreId(Long offreId);

    List<Candidature> findByStatutContainingIgnoreCase(String statut);

    /**
     * Fonctionnalité ajoutée (isolation multi-entreprise) : toutes les
     * candidatures reçues sur les offres d'une entreprise donnée — utilisé
     * pour scoper la liste globale des candidatures et, indirectement, celle
     * des fiches candidats (CandidatService) à l'entreprise du recruteur
     * connecté plutôt que de renvoyer les données de toutes les entreprises.
     */
    List<Candidature> findByOffre_EntrepriseId(Long entrepriseId);

    List<Candidature> findByOffre_EntrepriseIdAndStatutContainingIgnoreCase(Long entrepriseId, String statut);

    /**
     * Fonctionnalité ajoutée : "Décisions manager" — historique des décisions
     * déjà prises (date_decision_manager renseignée), scopé à l'entreprise du
     * manager connecté, du plus récent au plus ancien.
     */
    List<Candidature> findByOffre_EntrepriseIdAndDateDecisionManagerIsNotNullOrderByDateDecisionManagerDesc(Long entrepriseId);

    List<Candidature> findByDateDecisionManagerIsNotNullOrderByDateDecisionManagerDesc();
}
