package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.EvaluationCandidatDtos.EvaluationRequest;
import com.stage.recrutementaibackend.dto.EvaluationCandidatDtos.EvaluationResponse;
import com.stage.recrutementaibackend.service.EvaluationCandidatService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Évaluations formelles d'un candidat par les recruteurs (Admin/Recruteur >
 * Fiche candidat > Évaluations). Toujours saisies manuellement — jamais une
 * note générée ou déduite automatiquement.
 */
@RestController
@RequestMapping("/api/candidats")
@PreAuthorize("hasAnyRole('RECRUTEUR', 'MANAGER', 'ADMIN')")
public class EvaluationCandidatController {

    private final EvaluationCandidatService evaluationCandidatService;

    public EvaluationCandidatController(EvaluationCandidatService evaluationCandidatService) {
        this.evaluationCandidatService = evaluationCandidatService;
    }

    @GetMapping("/{candidatId}/evaluations")
    public List<EvaluationResponse> lister(@PathVariable Long candidatId) {
        return evaluationCandidatService.lister(candidatId);
    }

    @PostMapping("/{candidatId}/evaluations")
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluationResponse ajouter(
            Authentication authentication,
            @PathVariable Long candidatId,
            @RequestBody EvaluationRequest request
    ) {
        return evaluationCandidatService.ajouter(candidatId, request, currentUserId(authentication));
    }

    @DeleteMapping("/evaluations/{evaluationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long evaluationId) {
        evaluationCandidatService.supprimer(evaluationId);
    }

    private Long currentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }
}
