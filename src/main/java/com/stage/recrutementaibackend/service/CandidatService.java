package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CandidatService {

    private final CandidatRepository candidatRepository;

    public CandidatService(
            CandidatRepository candidatRepository
    ) {
        this.candidatRepository = candidatRepository;
    }

    public List<Candidat> getAllCandidats() {
        return candidatRepository.findAll();
    }

    public Candidat ajouterCandidat(Candidat candidat) {
        return candidatRepository.save(candidat);
    }

    public Candidat modifierCandidat(
            Long id,
            Candidat candidatModifie
    ) {
        Candidat candidatExistant = candidatRepository
                .findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Candidat introuvable avec l'id : " + id
                        )
                );

        candidatExistant.setNom(candidatModifie.getNom());
        candidatExistant.setPrenom(candidatModifie.getPrenom());
        candidatExistant.setEmail(candidatModifie.getEmail());
        candidatExistant.setTelephone(
                candidatModifie.getTelephone()
        );

        return candidatRepository.save(candidatExistant);
    }

    public void supprimerCandidat(Long id) {
        if (!candidatRepository.existsById(id)) {
            throw new RuntimeException(
                    "Candidat introuvable avec l'id : " + id
            );
        }

        candidatRepository.deleteById(id);
    }
    public List<Candidat> rechercherParNom(String nom) {
        return candidatRepository.findByNomContainingIgnoreCase(nom);
    }
    public Candidat getCandidatById(Long id) {
        return candidatRepository.findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Candidat introuvable avec l'id : " + id
                        )
                );
    }

    public Candidat ensureCandidatForUtilisateur(Utilisateur utilisateur) {
        return candidatRepository.findByUtilisateurId(utilisateur.getId())
                .orElseGet(() -> {
                    Candidat candidat = new Candidat();
                    candidat.setNom(utilisateur.getNom());
                    candidat.setPrenom(utilisateur.getPrenom());
                    candidat.setEmail(utilisateur.getEmail());
                    candidat.setTelephone(utilisateur.getTelephone());
                    candidat.setUtilisateur(utilisateur);
                    return candidatRepository.save(candidat);
                });
    }
}