package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.CandidatStatistiquesDtos.CandidatDashboardResponse;
import com.stage.recrutementaibackend.service.CandidatStatistiquesService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Un seul endpoint consolidé pour les deux pages candidat "Statistiques" et
 * "Tableaux de bord" — même approche que StatisticsController côté admin :
 * un unique appel réseau, tout le calcul se fait dans
 * CandidatStatistiquesService.
 */
@RestController
@RequestMapping("/api/candidat/statistiques")
@PreAuthorize("hasRole('CANDIDAT')")
public class CandidatStatistiquesController {

    private final CandidatStatistiquesService candidatStatistiquesService;

    public CandidatStatistiquesController(CandidatStatistiquesService candidatStatistiquesService) {
        this.candidatStatistiquesService = candidatStatistiquesService;
    }

    @GetMapping("/dashboard")
    public CandidatDashboardResponse getDashboard(Authentication authentication) {
        return candidatStatistiquesService.getDashboard(authentication);
    }
}
