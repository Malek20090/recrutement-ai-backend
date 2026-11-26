package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.ManagerDecisionDtos.DecisionHistoriqueDto;
import com.stage.recrutementaibackend.dto.ManagerDecisionDtos.DecisionRequest;
import com.stage.recrutementaibackend.dto.ManagerDecisionDtos.FileAttenteItemDto;
import com.stage.recrutementaibackend.service.ManagerDecisionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manager/decisions")
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
public class ManagerDecisionController {

    private final ManagerDecisionService managerDecisionService;

    public ManagerDecisionController(ManagerDecisionService managerDecisionService) {
        this.managerDecisionService = managerDecisionService;
    }

    @GetMapping("/file-attente")
    public List<FileAttenteItemDto> getFileAttente(Authentication authentication) {
        return managerDecisionService.getFileAttente(authentication);
    }

    @PostMapping("/{candidatureId}")
    public DecisionHistoriqueDto prendreDecision(
            Authentication authentication,
            @PathVariable Long candidatureId,
            @RequestBody DecisionRequest request
    ) {
        return managerDecisionService.prendreDecision(authentication, candidatureId, request);
    }

    @GetMapping("/historique")
    public List<DecisionHistoriqueDto> getHistorique(Authentication authentication) {
        return managerDecisionService.getHistorique(authentication);
    }
}
