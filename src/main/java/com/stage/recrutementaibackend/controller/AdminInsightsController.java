package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.AdminInsightsDtos.ActivityTrendResponse;
import com.stage.recrutementaibackend.dto.AdminInsightsDtos.RecruiterRankingResponse;
import com.stage.recrutementaibackend.dto.AdminInsightsDtos.SecurityAnomaliesResponse;
import com.stage.recrutementaibackend.dto.AdminInsightsDtos.SmartAlertsResponse;
import com.stage.recrutementaibackend.service.ActivityTrendService;
import com.stage.recrutementaibackend.service.RecruiterRankingService;
import com.stage.recrutementaibackend.service.SecurityAnomalyService;
import com.stage.recrutementaibackend.service.SmartAlertService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Fonctionnalités "intelligentes" de la page Admin > Recruteurs : alertes
 * intelligentes, classement des recruteurs, détection d'activité
 * inhabituelle. Réservé aux administrateurs, comme le reste de la gestion
 * des comptes (voir UtilisateurController).
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminInsightsController {

    private final SmartAlertService smartAlertService;
    private final RecruiterRankingService recruiterRankingService;
    private final SecurityAnomalyService securityAnomalyService;
    private final ActivityTrendService activityTrendService;

    public AdminInsightsController(
            SmartAlertService smartAlertService,
            RecruiterRankingService recruiterRankingService,
            SecurityAnomalyService securityAnomalyService,
            ActivityTrendService activityTrendService
    ) {
        this.smartAlertService = smartAlertService;
        this.recruiterRankingService = recruiterRankingService;
        this.securityAnomalyService = securityAnomalyService;
        this.activityTrendService = activityTrendService;
    }

    @GetMapping("/recruiters/smart-alerts")
    public SmartAlertsResponse getSmartAlerts() {
        return smartAlertService.genererAlertes();
    }

    @GetMapping("/recruiters/ranking")
    public RecruiterRankingResponse getRanking(
            @RequestParam(required = false, defaultValue = "30d") String period
    ) {
        return recruiterRankingService.classer(period);
    }

    @GetMapping("/security/anomalies")
    public SecurityAnomaliesResponse getAnomalies() {
        return securityAnomalyService.detecter();
    }

    @GetMapping("/recruiters/activity-trend")
    public ActivityTrendResponse getActivityTrend(
            @RequestParam(required = false, defaultValue = "6mois") String periode
    ) {
        return activityTrendService.genererTendance(periode);
    }
}
