package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.service.CandidatureService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/candidatures")
public class CandidatureController {

    private final CandidatureService candidatureService;

    public CandidatureController(CandidatureService candidatureService) {
        this.candidatureService = candidatureService;
    }

    @GetMapping
    public List<Candidature> getAllCandidatures() {
        return candidatureService.getAllCandidatures();
    }

    @GetMapping("/{id}")
    public Candidature getCandidatureById(@PathVariable Long id) {
        return candidatureService.getCandidatureById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Candidature ajouterCandidature(
            Authentication authentication,
            @RequestBody Candidature candidature
    ) {
        return candidatureService.ajouterCandidature(candidature, authentication);
    }

    @PutMapping("/{id}")
    public Candidature modifierCandidature(
            @PathVariable Long id,
            @RequestBody Candidature candidature
    ) {
        return candidatureService.modifierCandidature(id, candidature);
    }

    @PatchMapping("/{id}/statut")
    public Candidature modifierStatut(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload
    ) {
        return candidatureService.modifierStatut(
                id,
                payload.get("statut")
        );
    }

    @GetMapping("/candidat/{candidatId}")
    public List<Candidature> getCandidaturesParCandidat(
            @PathVariable Long candidatId
    ) {
        return candidatureService.getCandidaturesParCandidat(candidatId);
    }

    @GetMapping("/offre/{offreId}")
    public List<Candidature> getCandidaturesParOffre(
            @PathVariable Long offreId
    ) {
        return candidatureService.getCandidaturesParOffre(offreId);
    }

    @GetMapping("/recherche")
    public List<Candidature> rechercherParStatut(
            @RequestParam String statut
    ) {
        return candidatureService.rechercherParStatut(statut);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerCandidature(@PathVariable Long id) {
        candidatureService.supprimerCandidature(id);
    }
}
