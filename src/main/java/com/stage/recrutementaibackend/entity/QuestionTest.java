package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

/**
 * Fonctionnalité ajoutée : "Tests techniques" côté candidat. Banque de
 * questions rédigée pour ce projet (contenu applicatif, pas des données
 * utilisateur) : options stockées en JSON, index de la bonne réponse et
 * explication conservés uniquement côté serveur — jamais envoyés au client
 * avant la correction (voir TestTechniqueService).
 */
@Entity
@Table(name = "questions_test")
public class QuestionTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ANGULAR, SPRING_BOOT, SQL, JAVASCRIPT ou GIT. */
    @Column(nullable = false, length = 40)
    private String categorie;

    /** DEBUTANT, INTERMEDIAIRE ou AVANCE. */
    @Column(nullable = false, length = 20)
    private String niveau = "INTERMEDIAIRE";

    @Column(nullable = false, columnDefinition = "TEXT")
    private String enonce;

    @Column(name = "options_json", nullable = false, columnDefinition = "LONGTEXT")
    private String optionsJson;

    @Column(name = "index_reponse_correcte", nullable = false)
    private int indexReponseCorrecte;

    @Column(columnDefinition = "TEXT")
    private String explication;

    public QuestionTest() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getEnonce() {
        return enonce;
    }

    public void setEnonce(String enonce) {
        this.enonce = enonce;
    }

    public String getOptionsJson() {
        return optionsJson;
    }

    public void setOptionsJson(String optionsJson) {
        this.optionsJson = optionsJson;
    }

    public int getIndexReponseCorrecte() {
        return indexReponseCorrecte;
    }

    public void setIndexReponseCorrecte(int indexReponseCorrecte) {
        this.indexReponseCorrecte = indexReponseCorrecte;
    }

    public String getExplication() {
        return explication;
    }

    public void setExplication(String explication) {
        this.explication = explication;
    }
}
