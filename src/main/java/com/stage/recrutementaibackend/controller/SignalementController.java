package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.SignalementProblemeDtos.SignalementProblemeRequest;
import com.stage.recrutementaibackend.dto.SignalementProblemeDtos.SignalementProblemeResponse;
import com.stage.recrutementaibackend.service.SignalementProblemeService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Accessible à tout utilisateur authentifié (pas de rôle dédié) : la
 * fonctionnalité "Signaler un problème" n'est pas spécifique aux candidats,
 * même si c'est là qu'elle est exposée côté frontend pour l'instant.
 */
@RestController
@RequestMapping("/api/signalements")
public class SignalementController {

    private final SignalementProblemeService signalementProblemeService;

    public SignalementController(SignalementProblemeService signalementProblemeService) {
        this.signalementProblemeService = signalementProblemeService;
    }

    @GetMapping
    public List<SignalementProblemeResponse> getMesSignalements(Authentication authentication) {
        return signalementProblemeService.getMesSignalements(authentication);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SignalementProblemeResponse creerSignalement(
            Authentication authentication,
            @RequestBody SignalementProblemeRequest request
    ) {
        return signalementProblemeService.creerSignalement(authentication, request);
    }
}
