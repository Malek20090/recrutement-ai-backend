package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.QuestionTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionTestRepository extends JpaRepository<QuestionTest, Long> {

    List<QuestionTest> findByCategorie(String categorie);

    long countByCategorie(String categorie);

    List<QuestionTest> findByCategorieAndNiveau(String categorie, String niveau);

    long countByCategorieAndNiveau(String categorie, String niveau);
}
