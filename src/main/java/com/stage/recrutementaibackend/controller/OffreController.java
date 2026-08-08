package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.entity.Offre;
import com.stage.recrutementaibackend.service.OffreService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/offres")
public class OffreController {

    private final OffreService offreService;

    public OffreController(OffreService offreService) {
        this.offreService = offreService;
    }

    @GetMapping
    public List<Offre> getAllOffres() {
        return offreService.getAllOffres();
    }

    @PostMapping
    public Offre ajouterOffre(@RequestBody Offre offre) {
        return offreService.ajouterOffre(offre);
    }

    @GetMapping("/{id}")
    public Offre getOffreById(@PathVariable Long id) {
        return offreService.getOffreById(id);
    }

    @PutMapping("/{id}")
    public Offre modifierOffre(
            @PathVariable Long id,
            @RequestBody Offre offre
    ) {
        return offreService.modifierOffre(id, offre);
    }

    @DeleteMapping("/{id}")
    public void supprimerOffre(@PathVariable Long id) {
        offreService.supprimerOffre(id);
    }

    @GetMapping("/recherche")
    public List<Offre> rechercherOffres(
            @RequestParam String titre
    ) {
        return offreService.rechercherParTitre(titre);
    }
}
