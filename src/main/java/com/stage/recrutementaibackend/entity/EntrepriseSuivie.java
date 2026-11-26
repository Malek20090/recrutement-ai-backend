package com.stage.recrutementaibackend.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "entreprises_suivies",
        uniqueConstraints = @UniqueConstraint(columnNames = {"candidat_id", "entreprise_id"})
)
public class EntrepriseSuivie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidat_id", nullable = false)
    private Long candidatId;

    @Column(name = "entreprise_id", nullable = false)
    private Long entrepriseId;

    public EntrepriseSuivie() {
    }

    public EntrepriseSuivie(Long candidatId, Long entrepriseId) {
        this.candidatId = candidatId;
        this.entrepriseId = entrepriseId;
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

    public Long getEntrepriseId() {
        return entrepriseId;
    }

    public void setEntrepriseId(Long entrepriseId) {
        this.entrepriseId = entrepriseId;
    }
}
