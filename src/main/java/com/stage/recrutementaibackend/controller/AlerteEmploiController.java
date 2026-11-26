package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.AlerteEmploiDtos.AlerteEmploiRequest;
import com.stage.recrutementaibackend.dto.AlerteEmploiDtos.AlerteEmploiResponse;
import com.stage.recrutementaibackend.service.AlerteEmploiService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alertes-emploi")
@PreAuthorize("hasRole('CANDIDAT')")
public class AlerteEmploiController {

    private final AlerteEmploiService alerteEmploiService;

    public AlerteEmploiController(AlerteEmploiService alerteEmploiService) {
        this.alerteEmploiService = alerteEmploiService;
    }

    @GetMapping
    public List<AlerteEmploiResponse> getMesAlertes(Authentication authentication) {
        return alerteEmploiService.getMesAlertes(authentication);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlerteEmploiResponse creerAlerte(
            Authentication authentication,
            @RequestBody AlerteEmploiRequest request
    ) {
        return alerteEmploiService.creerAlerte(authentication, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerAlerte(Authentication authentication, @PathVariable Long id) {
        alerteEmploiService.supprimerAlerte(authentication, id);
    }
}
