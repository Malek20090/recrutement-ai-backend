package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Fonctionnalité ajoutée : "Tests techniques" côté candidat. Un résultat par
 * quiz passé (une catégorie), calculé et enregistré côté serveur uniquement
 * (voir TestTechniqueService#soumettreTest) — jamais saisi ou modifié par le
 * client.
 */
@Entity
@Table(name = "resultats_test")
public class ResultatTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_id", nullable = false)
    private Long utilisateurId;

    @Column(nullable = false, length = 40)
    private String categorie;

    /** DEBUTANT, INTERMEDIAIRE ou AVANCE — niveau choisi pour ce passage. */
    @Column(nullable = false, length = 20)
    private String niveau = "INTERMEDIAIRE";

    @Column(nullable = false)
    private int score;

    @Column(name = "bonnes_reponses", nullable = false)
    private int bonnesReponses;

    @Column(name = "total_questions", nullable = false)
    private int totalQuestions;

    @Column(name = "date_passage")
    private LocalDateTime datePassage;

    public ResultatTest() {
    }

    @PrePersist
    public void prePersist() {
        if (datePassage == null) {
            datePassage = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Long utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getBonnesReponses() {
        return bonnesReponses;
    }

    public void setBonnesReponses(int bonnesReponses) {
        this.bonnesReponses = bonnesReponses;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public LocalDateTime getDatePassage() {
        return datePassage;
    }

    public void setDatePassage(LocalDateTime datePassage) {
        this.datePassage = datePassage;
    }
}
