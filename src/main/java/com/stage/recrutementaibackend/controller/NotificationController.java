package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.NotificationDtos.NotificationCreateRequest;
import com.stage.recrutementaibackend.dto.NotificationDtos.NotificationPreferenceRequest;
import com.stage.recrutementaibackend.dto.NotificationDtos.NotificationPreferenceResponse;
import com.stage.recrutementaibackend.dto.NotificationDtos.NotificationResponse;
import com.stage.recrutementaibackend.dto.NotificationDtos.PageDto;
import com.stage.recrutementaibackend.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Centre de notifications (PHASE 1). Toutes les routes sont scopées sur
 * l'utilisateur authentifié (recruteur, manager ou candidat) : le
 * destinataire est déduit du token JWT, jamais d'un paramètre client, pour
 * qu'un utilisateur ne puisse jamais lire ou modifier les notifications d'un
 * autre (voir NotificationService.trouverPourDestinataire).
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public PageDto<NotificationResponse> rechercher(
            Authentication authentication,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Boolean read,
            @RequestParam(required = false) String tri,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size
    ) {
        return notificationService.rechercher(currentUserId(authentication), search, type, priority, read, tri, page, size);
    }

    @GetMapping("/unread/count")
    public Map<String, Long> getUnreadCount(Authentication authentication) {
        return Map.of("count", notificationService.getUnreadCount(currentUserId(authentication)));
    }

    @GetMapping("/today/count")
    public Map<String, Long> getTodayCount(Authentication authentication) {
        return Map.of("count", notificationService.getTodayCount(currentUserId(authentication)));
    }

    @GetMapping("/priority/count")
    public Map<String, Long> getPriorityCount(Authentication authentication) {
        return Map.of("count", notificationService.getPriorityCount(currentUserId(authentication)));
    }

    @GetMapping("/ia/count")
    public Map<String, Long> getIaCount(Authentication authentication) {
        return Map.of("count", notificationService.getIaCount(currentUserId(authentication)));
    }

    /**
     * Création manuelle. Le destinataire est toujours l'utilisateur
     * authentifié : impossible de créer une notification pour quelqu'un
     * d'autre via cet endpoint. Sert aussi de point d'entrée technique pour
     * les futures règles automatiques (Phase 2).
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponse creer(
            Authentication authentication,
            @RequestBody NotificationCreateRequest request
    ) {
        return notificationService.creer(request, currentUserId(authentication));
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse marquerLu(Authentication authentication, @PathVariable Long id) {
        return notificationService.marquerLu(id, currentUserId(authentication));
    }

    @PatchMapping("/{id}/unread")
    public NotificationResponse marquerNonLu(Authentication authentication, @PathVariable Long id) {
        return notificationService.marquerNonLu(id, currentUserId(authentication));
    }

    @PatchMapping("/read-all")
    public Map<String, Long> marquerToutLu(Authentication authentication) {
        return Map.of("updated", notificationService.marquerToutLu(currentUserId(authentication)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(Authentication authentication, @PathVariable Long id) {
        notificationService.supprimer(id, currentUserId(authentication));
    }

    /**
     * PHASE 4 : préférences de notification (quelles catégories génèrent des
     * notifications pour l'utilisateur connecté). Un utilisateur qui n'a
     * jamais enregistré de préférences reçoit toutes les catégories
     * activées (voir NotificationService#obtenirPreferences).
     */
    @GetMapping("/preferences")
    public NotificationPreferenceResponse obtenirPreferences(Authentication authentication) {
        return notificationService.obtenirPreferences(currentUserId(authentication));
    }

    @PutMapping("/preferences")
    public NotificationPreferenceResponse mettreAJourPreferences(
            Authentication authentication,
            @RequestBody NotificationPreferenceRequest request
    ) {
        return notificationService.mettreAJourPreferences(currentUserId(authentication), request);
    }

    private Long currentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }
}
