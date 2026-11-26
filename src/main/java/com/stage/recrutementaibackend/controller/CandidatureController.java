package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.OffreDtos.MatchResultDto;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.service.CandidatureService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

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
    @PreAuthorize("hasAnyRole('RECRUTEUR', 'MANAGER', 'ADMIN')")
    public List<Candidature> getAllCandidatures(Authentication authentication) {
        return candidatureService.getAllCandidatures(authentication);
    }

    @GetMapping("/{id}")
    public Candidature getCandidatureById(
            Authentication authentication,
            @PathVariable Long id
    ) {
        Candidature candidature = candidatureService.getCandidatureById(id);

        if (!candidatureService.estProprietaire(authentication, candidature)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé à cette candidature.");
        }

        return candidature;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CANDIDAT')")
    public Candidature ajouterCandidature(
            Authentication authentication,
            @RequestBody Candidature candidature
    ) {
        return candidatureService.ajouterCandidature(candidature, authentication);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUTEUR', 'MANAGER', 'ADMIN')")
    public Candidature modifierCandidature(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody Candidature candidature
    ) {
        return candidatureService.modifierCandidature(id, candidature, authentication);
    }

    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAnyRole('RECRUTEUR', 'MANAGER', 'ADMIN')")
    public Candidature modifierStatut(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody Map<String, String> payload
    ) {
        return candidatureService.modifierStatut(
                id,
                payload.get("statut"),
                authentication
        );
    }

    @GetMapping("/candidat/{candidatId}")
    public List<Candidature> getCandidaturesParCandidat(
            Authentication authentication,
            @PathVariable Long candidatId
    ) {
        if (!candidatureService.estCandidatCourant(authentication, candidatId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé.");
        }

        return candidatureService.getCandidaturesParCandidat(candidatId);
    }

    /**
     * Correctif : "Mes candidatures" (espace candidat) — le candidat n'a
     * pas besoin de connaître son propre candidatId, contrairement à
     * /candidat/{candidatId} (utilisé côté recruteur, fiche candidat). Ne
     * renvoie jamais que les candidatures du compte connecté.
     */
    @GetMapping("/moi")
    @PreAuthorize("hasRole('CANDIDAT')")
    public List<Candidature> getMesCandidatures(Authentication authentication) {
        return candidatureService.getCandidaturesDuCandidatCourant(authentication);
    }

    @GetMapping("/offre/{offreId}")
    @PreAuthorize("hasAnyRole('RECRUTEUR', 'MANAGER', 'ADMIN')")
    public List<Candidature> getCandidaturesParOffre(
            Authentication authentication,
            @PathVariable Long offreId
    ) {
        return candidatureService.getCandidaturesParOffre(offreId, authentication);
    }

    @GetMapping("/{id}/match")
    @PreAuthorize("hasAnyRole('RECRUTEUR', 'MANAGER', 'ADMIN')")
    public MatchResultDto getMatch(@PathVariable Long id) {
        return candidatureService.calculerMatch(id);
    }

    @GetMapping("/recherche")
    @PreAuthorize("hasAnyRole('RECRUTEUR', 'MANAGER', 'ADMIN')")
    public List<Candidature> rechercherParStatut(
            Authentication authentication,
            @RequestParam String statut
    ) {
        return candidatureService.rechercherParStatut(statut, authentication);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('RECRUTEUR', 'ADMIN', 'CANDIDAT')")
    public void supprimerCandidature(Authentication authentication, @PathVariable Long id) {
        candidatureService.supprimerCandidature(id, authentication);
    }

    /**
     * Fonctionnalité ajoutée : lettre d'offre PDF téléchargeable pour une
     * candidature ACCEPTEE. Accessible au candidat concerné (sa propre
     * lettre) et au recruteur/manager de l'entreprise (voir
     * CandidatureService#genererLettreOffre pour le détail des vérifications
     * d'accès et de statut).
     */
    @GetMapping("/{id}/lettre-offre")
    public ResponseEntity<byte[]> genererLettreOffre(
            Authentication authentication,
            @PathVariable Long id
    ) {
        byte[] pdf = candidatureService.genererLettreOffre(id, authentication);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(
                ContentDisposition.attachment().filename("lettre-offre-" + id + ".pdf").build()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
