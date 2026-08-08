package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.entity.Offre;
import com.stage.recrutementaibackend.repository.OffreRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OffreService {

    private final OffreRepository offreRepository;

    public OffreService(OffreRepository offreRepository) {
        this.offreRepository = offreRepository;
    }

    public List<Offre> getAllOffres() {
        return offreRepository.findAll();
    }

    public Offre ajouterOffre(Offre offre) {
        return offreRepository.save(offre);
    }

    public Offre getOffreById(Long id) {
        return offreRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Offre introuvable avec l'id : " + id));
    }

    public Offre modifierOffre(Long id, Offre offre) {

        Offre offreExistante = offreRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Offre introuvable"));

        offreExistante.setTitre(offre.getTitre());
        offreExistante.setDescription(offre.getDescription());
        offreExistante.setEntreprise(offre.getEntreprise());
        offreExistante.setVille(offre.getVille());
        offreExistante.setSalaire(offre.getSalaire());
        offreExistante.setDatePublication(offre.getDatePublication());

        return offreRepository.save(offreExistante);
    }

    public void supprimerOffre(Long id) {
        offreRepository.deleteById(id);
    }

    public List<Offre> rechercherParTitre(String titre) {
        return offreRepository.findByTitreContainingIgnoreCase(titre);
    }
}
