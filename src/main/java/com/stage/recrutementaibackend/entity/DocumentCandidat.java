package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Fonctionnalité ajoutée : "Documents" côté candidat. Le fichier binaire est
 * stocké sur disque (dossier uploads/documents), même mécanisme que le logo
 * d'entreprise (EntrepriseController) — cette entité ne garde que les
 * métadonnées et l'URL relative servie par WebConfig.
 */
@Entity
@Table(name = "documents_candidat")
public class DocumentCandidat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidat_id", nullable = false)
    private Long candidatId;

    /** CV, LETTRE_MOTIVATION, DIPLOME, CERTIFICAT ou AUTRE. */
    @Column(nullable = false, length = 40)
    private String categorie = "AUTRE";

    @Column(name = "nom_original", nullable = false)
    private String nomOriginal;

    @Column(name = "nom_fichier", nullable = false)
    private String nomFichier;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(name = "type_mime")
    private String typeMime;

    @Column(name = "taille_octets", nullable = false)
    private long tailleOctets;

    @Column(name = "date_ajout")
    private LocalDateTime dateAjout;

    public DocumentCandidat() {
    }

    @PrePersist
    public void prePersist() {
        if (dateAjout == null) {
            dateAjout = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCandidatId() {
        return candidatId;
    }

    public void setCandidatId(Long candidatId) {
        this.candidatId = candidatId;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getNomOriginal() {
        return nomOriginal;
    }

    public void setNomOriginal(String nomOriginal) {
        this.nomOriginal = nomOriginal;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public void setNomFichier(String nomFichier) {
        this.nomFichier = nomFichier;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getTypeMime() {
        return typeMime;
    }

    public void setTypeMime(String typeMime) {
        this.typeMime = typeMime;
    }

    public long getTailleOctets() {
        return tailleOctets;
    }

    public void setTailleOctets(long tailleOctets) {
        this.tailleOctets = tailleOctets;
    }

    public LocalDateTime getDateAjout() {
        return dateAjout;
    }

    public void setDateAjout(LocalDateTime dateAjout) {
        this.dateAjout = dateAjout;
    }
}
