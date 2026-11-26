package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.NoteCandidatDtos.NoteRequest;
import com.stage.recrutementaibackend.dto.NoteCandidatDtos.NoteResponse;
import com.stage.recrutementaibackend.service.NoteCandidatService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Notes internes des recruteurs sur un candidat (Admin/Recruteur > Fiche
 * candidat > Notes). Toujours de vraies notes saisies par un recruteur —
 * jamais générées ou pré-remplies.
 */
@RestController
@RequestMapping("/api/candidats")
@PreAuthorize("hasAnyRole('RECRUTEUR', 'MANAGER', 'ADMIN')")
public class NoteCandidatController {

    private final NoteCandidatService noteCandidatService;

    public NoteCandidatController(NoteCandidatService noteCandidatService) {
        this.noteCandidatService = noteCandidatService;
    }

    @GetMapping("/{candidatId}/notes")
    public List<NoteResponse> lister(@PathVariable Long candidatId) {
        return noteCandidatService.lister(candidatId);
    }

    @PostMapping("/{candidatId}/notes")
    @ResponseStatus(HttpStatus.CREATED)
    public NoteResponse ajouter(
            Authentication authentication,
            @PathVariable Long candidatId,
            @RequestBody NoteRequest request
    ) {
        return noteCandidatService.ajouter(candidatId, request, currentUserId(authentication));
    }

    @PutMapping("/notes/{noteId}")
    public NoteResponse modifier(@PathVariable Long noteId, @RequestBody NoteRequest request) {
        return noteCandidatService.modifier(noteId, request);
    }

    @DeleteMapping("/notes/{noteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long noteId) {
        noteCandidatService.supprimer(noteId);
    }

    private Long currentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }
}
