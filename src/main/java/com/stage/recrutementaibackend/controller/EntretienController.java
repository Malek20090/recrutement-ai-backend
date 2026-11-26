package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.EntretienDtos.EntretienResponse;
import com.stage.recrutementaibackend.dto.EntretienDtos.EntretienStatsDto;
import com.stage.recrutementaibackend.dto.EntretienDtos.EntretienUpsertRequest;
import com.stage.recrutementaibackend.dto.EntretienDtos.PageDto;
import com.stage.recrutementaibackend.service.EntretienService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/entretiens")
public class EntretienController {

    private final EntretienService entretienService;

    public EntretienController(EntretienService entretienService) {
        this.entretienService = entretienService;
    }

    @GetMapping
    public PageDto<EntretienResponse> rechercher(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String date,
            @RequestParam(required = false, defaultValue = "recentes") String tri,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        return entretienService.rechercher(search, statut, type, date, tri, page, size);
    }

    @GetMapping("/stats")
    public EntretienStatsDto getStats() {
        return entretienService.getStats();
    }

    @GetMapping("/{id}")
    public EntretienResponse getById(@PathVariable Long id) {
        return entretienService.getById(id);
    }

    /**
     * Fonctionnalité ajoutée (fiche candidat recruteur, onglet Entretiens) :
     * tous les entretiens d'un candidat donné, triés du plus récent au plus
     * ancien.
     */
    @GetMapping("/candidat/{candidatId}")
    public List<EntretienResponse> getByCandidatId(@PathVariable Long candidatId) {
        return entretienService.getByCandidatId(candidatId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntretienResponse creer(
            Authentication authentication,
            @RequestBody EntretienUpsertRequest request
    ) {
        return entretienService.creer(request, currentUserId(authentication));
    }

    @PutMapping("/{id}")
    public EntretienResponse modifier(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody EntretienUpsertRequest request
    ) {
        return entretienService.modifier(id, request, currentUserId(authentication));
    }

    @PatchMapping("/{id}/statut")
    public EntretienResponse modifierStatut(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody Map<String, String> payload
    ) {
        return entretienService.modifierStatut(id, payload.get("statut"), currentUserId(authentication));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(Authentication authentication, @PathVariable Long id) {
        entretienService.supprimer(id, currentUserId(authentication));
    }

    private Long currentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }
}
