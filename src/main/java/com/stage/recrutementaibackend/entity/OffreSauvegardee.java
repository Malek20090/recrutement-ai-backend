package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "offres_sauvegardees",
        uniqueConstraints = @UniqueConstraint(columnNames = {"candidat_id", "offre_id"})
)
public class OffreSauvegardee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidat_id", nullable = false)
    private Long candidatId;

    @Column(name = "offre_id", nullable = false)
    private Long offreId;

    public OffreSauvegardee() {
    }

    public OffreSauvegardee(Long candidatId, Long offreId) {
        this.candidatId = candidatId;
        this.offreId = offreId;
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

    public Long getOffreId() {
        return offreId;
    }

    public void setOffreId(Long offreId) {
        this.offreId = offreId;
    }
}
