package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.service.CandidatService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidats")
public class CandidatController {

    private final CandidatService candidatService;

    public CandidatController(
            CandidatService candidatService
    ) {
        this.candidatService = candidatService;
    }

    @GetMapping
    public List<Candidat> getAllCandidats() {
        return candidatService.getAllCandidats();
    }

    @PostMapping
    public Candidat ajouterCandidat(
            @RequestBody Candidat candidat
    ) {
        return candidatService.ajouterCandidat(candidat);
    }

    @PutMapping("/{id}")
    public Candidat modifierCandidat(
            @PathVariable Long id,
            @RequestBody Candidat candidat
    ) {
        return candidatService.modifierCandidat(
                id,
                candidat
        );
    }

    @DeleteMapping("/{id}")
    public void supprimerCandidat(
            @PathVariable Long id
    ) {
        candidatService.supprimerCandidat(id);
    }
    @GetMapping("/recherche")
    public List<Candidat> rechercher(@RequestParam String nom) {
        return candidatService.rechercherParNom(nom);
    }
    @GetMapping("/{id}")
    public Candidat getCandidatById(
            @PathVariable Long id
    ) {
        return candidatService.getCandidatById(id);
    }
}
