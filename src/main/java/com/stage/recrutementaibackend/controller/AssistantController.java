package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.AssistantOffreDtos.AssistantOffreRequest;
import com.stage.recrutementaibackend.dto.AssistantOffreDtos.AssistantOffreResponse;
import com.stage.recrutementaibackend.service.AssistantOffreService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assistant")
@PreAuthorize("hasRole('CANDIDAT')")
public class AssistantController {

    private final AssistantOffreService assistantOffreService;

    public AssistantController(AssistantOffreService assistantOffreService) {
        this.assistantOffreService = assistantOffreService;
    }

    @PostMapping("/offres/{offreId}")
    public AssistantOffreResponse demander(
            Authentication authentication,
            @PathVariable Long offreId,
            @RequestBody AssistantOffreRequest request
    ) {
        return assistantOffreService.repondre(
                currentUserId(authentication),
                offreId,
                request.getQuestion(),
                request.getHistorique()
        );
    }

    private Long currentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }
}
