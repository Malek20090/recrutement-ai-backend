package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.ResultatTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ResultatTestRepository extends JpaRepository<ResultatTest, Long> {

    List<ResultatTest> findByUtilisateurIdOrderByDatePassageDesc(Long utilisateurId);

    List<ResultatTest> findByUtilisateurIdAndCategorieOrderByDatePassageDesc(Long utilisateurId, String categorie);

    Optional<ResultatTest> findTopByUtilisateurIdAndCategorieOrderByScoreDesc(Long utilisateurId, String categorie);

    /**
     * Classement (leaderboard) réel : le meilleur score de chaque candidat
     * ayant déjà passé un test de cette catégorie, agrégé côté base de
     * données — jamais recalculé ou inventé côté service.
     */
    @Query("SELECT r.utilisateurId AS utilisateurId, MAX(r.score) AS meilleurScore "
            + "FROM ResultatTest r WHERE r.categorie = :categorie "
            + "GROUP BY r.utilisateurId ORDER BY MAX(r.score) DESC")
    List<MeilleurScoreParUtilisateur> trouverMeilleursScoresParCategorie(String categorie);

    interface MeilleurScoreParUtilisateur {
        Long getUtilisateurId();

        Integer getMeilleurScore();
    }
}
