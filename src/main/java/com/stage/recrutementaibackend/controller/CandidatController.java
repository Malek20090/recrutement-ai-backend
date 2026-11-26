package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.CandidatDtos.CandidatDetailResponse;
import com.stage.recrutementaibackend.dto.CandidatDtos.HistoriqueEvenement;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.service.CandidatService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Gestion des fiches candidats par les recruteurs/managers/admins.
 * Un candidat gère son propre profil via CvProfilController, pas ici.
 */
@RestController
@RequestMapping("/api/candidats")
@PreAuthorize("hasAnyRole('RECRUTEUR', 'MANAGER', 'ADMIN')")
public class CandidatController {

    private final CandidatService candidatService;

    public CandidatController(
            CandidatService candidatService
    ) {
        this.candidatService = candidatService;
    }

    @GetMapping
    public List<Candidat> getAllCandidats(Authentication authentication) {
        return candidatService.getAllCandidats(authentication);
    }

    @PostMapping
    public Candidat ajouterCandidat(
            Authentication authentication,
            @RequestBody Candidat candidat
    ) {
        return candidatService.ajouterCandidat(candidat, authentication);
    }

    @PutMapping("/{id}")
    public Candidat modifierCandidat(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody Candidat candidat
    ) {
        return candidatService.modifierCandidat(
                id,
                candidat,
                authentication
        );
    }

    @DeleteMapping("/{id}")
    public void supprimerCandidat(
            Authentication authentication,
            @PathVariable Long id
    ) {
        candidatService.supprimerCandidat(id, authentication);
    }
    @GetMapping("/recherche")
    public List<Candidat> rechercher(Authentication authentication, @RequestParam String nom) {
        return candidatService.rechercherParNom(nom, authentication);
    }
    @GetMapping("/{id}")
    public Candidat getCandidatById(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return candidatService.getCandidatById(id, authentication);
    }

    /**
     * Fonctionnalité ajoutée : fiche candidat agrégée pour la page de détail
     * recruteur (/recruteur/candidats/:id) — combine l'entité Candidat, son
     * CV structuré (quand un compte candidat est rattaché) et des compteurs
     * dérivés (candidatures/entretiens).
     */
    @GetMapping("/{id}/detail")
    public CandidatDetailResponse getDetail(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return candidatService.getDetail(id, authentication);
    }

    /**
     * Fonctionnalité ajoutée : changement rapide du statut du candidat
     * (sélecteur "Statut du candidat" de la fiche détail), séparé du PUT
     * complet pour ne pas exiger tous les champs à chaque changement.
     */
    @PatchMapping("/{id}/statut")
    public Candidat modifierStatut(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody Map<String, String> payload
    ) {
        return candidatService.modifierStatut(id, payload.get("statut"), authentication);
    }

    /**
     * Fonctionnalité ajoutée : historique réel du candidat (onglet
     * Historique de la fiche détail), reconstitué à partir du journal
     * d'audit déjà existant — jamais fabriqué.
     */
    @GetMapping("/{id}/historique")
    public List<HistoriqueEvenement> getHistorique(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return candidatService.getHistorique(id, authentication);
    }
}
