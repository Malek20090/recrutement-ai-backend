package com.stage.recrutementaibackend.dto;

import java.util.List;

public final class TestTechniqueDtos {

    private TestTechniqueDtos() {
    }

    public static class NiveauInfoDto {
        private String niveau;
        private String label;
        private int nombreQuestions;

        public String getNiveau() {
            return niveau;
        }

        public void setNiveau(String niveau) {
            this.niveau = niveau;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public int getNombreQuestions() {
            return nombreQuestions;
        }

        public void setNombreQuestions(int nombreQuestions) {
            this.nombreQuestions = nombreQuestions;
        }
    }

    public static class CategorieTestResponse {
        private String categorie;
        private String label;
        private int nombreQuestions;
        private Integer meilleurScore;
        private Integer dernierScore;
        private String dernierePassage;
        private boolean certificatDisponible;
        private List<NiveauInfoDto> niveaux;

        public String getCategorie() {
            return categorie;
        }

        public void setCategorie(String categorie) {
            this.categorie = categorie;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public int getNombreQuestions() {
            return nombreQuestions;
        }

        public void setNombreQuestions(int nombreQuestions) {
            this.nombreQuestions = nombreQuestions;
        }

        public Integer getMeilleurScore() {
            return meilleurScore;
        }

        public void setMeilleurScore(Integer meilleurScore) {
            this.meilleurScore = meilleurScore;
        }

        public Integer getDernierScore() {
            return dernierScore;
        }

        public void setDernierScore(Integer dernierScore) {
            this.dernierScore = dernierScore;
        }

        public String getDernierePassage() {
            return dernierePassage;
        }

        public void setDernierePassage(String dernierePassage) {
            this.dernierePassage = dernierePassage;
        }

        public boolean isCertificatDisponible() {
            return certificatDisponible;
        }

        public void setCertificatDisponible(boolean certificatDisponible) {
            this.certificatDisponible = certificatDisponible;
        }

        public List<NiveauInfoDto> getNiveaux() {
            return niveaux;
        }

        public void setNiveaux(List<NiveauInfoDto> niveaux) {
            this.niveaux = niveaux;
        }
    }

    public static class QuestionQuizDto {
        private Long id;
        private String enonce;
        private List<String> options;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getEnonce() {
            return enonce;
        }

        public void setEnonce(String enonce) {
            this.enonce = enonce;
        }

        public List<String> getOptions() {
            return options;
        }

        public void setOptions(List<String> options) {
            this.options = options;
        }
    }

    public static class DemarrerTestResponse {
        private String categorie;
        private String niveau;
        private String label;
        private int dureeSecondes;
        private List<QuestionQuizDto> questions;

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

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public int getDureeSecondes() {
            return dureeSecondes;
        }

        public void setDureeSecondes(int dureeSecondes) {
            this.dureeSecondes = dureeSecondes;
        }

        public List<QuestionQuizDto> getQuestions() {
            return questions;
        }

        public void setQuestions(List<QuestionQuizDto> questions) {
            this.questions = questions;
        }
    }

    public static class ReponseSoumiseDto {
        private Long questionId;
        private Integer indexChoisi;

        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public Integer getIndexChoisi() {
            return indexChoisi;
        }

        public void setIndexChoisi(Integer indexChoisi) {
            this.indexChoisi = indexChoisi;
        }
    }

    public static class SoumettreTestRequest {
        private String categorie;
        private String niveau;
        private List<ReponseSoumiseDto> reponses;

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

        public List<ReponseSoumiseDto> getReponses() {
            return reponses;
        }

        public void setReponses(List<ReponseSoumiseDto> reponses) {
            this.reponses = reponses;
        }
    }

    public static class CorrectionDto {
        private Long questionId;
        private String enonce;
        private List<String> options;
        private Integer indexChoisi;
        private int indexCorrect;
        private boolean correct;
        private String explication;

        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public String getEnonce() {
            return enonce;
        }

        public void setEnonce(String enonce) {
            this.enonce = enonce;
        }

        public List<String> getOptions() {
            return options;
        }

        public void setOptions(List<String> options) {
            this.options = options;
        }

        public Integer getIndexChoisi() {
            return indexChoisi;
        }

        public void setIndexChoisi(Integer indexChoisi) {
            this.indexChoisi = indexChoisi;
        }

        public int getIndexCorrect() {
            return indexCorrect;
        }

        public void setIndexCorrect(int indexCorrect) {
            this.indexCorrect = indexCorrect;
        }

        public boolean isCorrect() {
            return correct;
        }

        public void setCorrect(boolean correct) {
            this.correct = correct;
        }

        public String getExplication() {
            return explication;
        }

        public void setExplication(String explication) {
            this.explication = explication;
        }
    }

    public static class ResultatTestResponse {
        private String categorie;
        private String niveau;
        private String label;
        private int score;
        private int bonnesReponses;
        private int totalQuestions;
        private boolean reussite;
        private boolean certificatDisponible;
        private List<CorrectionDto> corrections;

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

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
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

        public boolean isReussite() {
            return reussite;
        }

        public void setReussite(boolean reussite) {
            this.reussite = reussite;
        }

        public boolean isCertificatDisponible() {
            return certificatDisponible;
        }

        public void setCertificatDisponible(boolean certificatDisponible) {
            this.certificatDisponible = certificatDisponible;
        }

        public List<CorrectionDto> getCorrections() {
            return corrections;
        }

        public void setCorrections(List<CorrectionDto> corrections) {
            this.corrections = corrections;
        }
    }

    public static class HistoriqueResultatDto {
        private Long id;
        private String categorie;
        private String niveau;
        private String label;
        private int score;
        private int bonnesReponses;
        private int totalQuestions;
        private String datePassage;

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

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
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

        public String getDatePassage() {
            return datePassage;
        }

        public void setDatePassage(String datePassage) {
            this.datePassage = datePassage;
        }
    }

    public static class BadgeDto {
        private String code;
        private String label;
        private String description;
        private String icone;
        private boolean obtenu;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getIcone() {
            return icone;
        }

        public void setIcone(String icone) {
            this.icone = icone;
        }

        public boolean isObtenu() {
            return obtenu;
        }

        public void setObtenu(boolean obtenu) {
            this.obtenu = obtenu;
        }
    }

    public static class ClassementEntryDto {
        private int rang;
        private String label;
        private int score;
        private boolean vousMeme;

        public int getRang() {
            return rang;
        }

        public void setRang(int rang) {
            this.rang = rang;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public int getScore() {
            return score;
        }

        public void setScore(int score) {
            this.score = score;
        }

        public boolean isVousMeme() {
            return vousMeme;
        }

        public void setVousMeme(boolean vousMeme) {
            this.vousMeme = vousMeme;
        }
    }
}
