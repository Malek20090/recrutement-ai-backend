package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.StatisticsDtos.StatisticsDashboardResponse;
import com.stage.recrutementaibackend.service.StatisticsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Un seul endpoint consolidé pour tout le tableau de bord Admin >
 * Statistiques, plutôt qu'une multitude d'endpoints étroits : voir
 * StatisticsService pour le détail du calcul de chaque section. Réservé aux
 * administrateurs, comme le reste des fonctionnalités globales de la
 * plateforme (voir AdminInsightsController).
 */
@RestController
@RequestMapping("/api/admin/statistics")
@PreAuthorize("hasRole('ADMIN')")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/dashboard")
    public StatisticsDashboardResponse getDashboard(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to
    ) {
        return statisticsService.getDashboard(parseOuNull(from), parseOuNull(to));
    }

    private LocalDate parseOuNull(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valeur);
        } catch (Exception exception) {
            return null;
        }
    }
}
