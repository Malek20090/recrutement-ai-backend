package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.OffreDtos.MatchResultDto;
import com.stage.recrutementaibackend.dto.OffreDtos.OffreResponse;
import com.stage.recrutementaibackend.entity.Offre;
import com.stage.recrutementaibackend.service.OffreService;
import org.springframework.security.core.Authentication;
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
    public OffreResponse getOffreById(@PathVariable Long id) {
        return offreService.getOffreResponseById(id);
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

    @GetMapping("/{id}/similar")
    public List<OffreResponse> getOffresSimilaires(@PathVariable Long id) {
        return offreService.getOffresSimilaires(id, 4);
    }

    @GetMapping("/{id}/match")
    public MatchResultDto getMatch(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return offreService.calculerMatch(currentUserId(authentication), id);
    }

    @GetMapping("/sauvegardees")
    public List<Long> getOffresSauvegardees(Authentication authentication) {
        return offreService.getIdsSauvegardes(currentUserId(authentication));
    }

    @PostMapping("/{id}/save")
    public void sauvegarderOffre(
            Authentication authentication,
            @PathVariable Long id
    ) {
        offreService.sauvegarderOffre(currentUserId(authentication), id);
    }

    @DeleteMapping("/{id}/save")
    public void retirerOffreSauvegardee(
            Authentication authentication,
            @PathVariable Long id
    ) {
        offreService.retirerOffreSauvegardee(currentUserId(authentication), id);
    }

    private Long currentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }
}
