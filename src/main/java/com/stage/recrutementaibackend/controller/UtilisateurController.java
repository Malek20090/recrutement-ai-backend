package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.UtilisateurActifRequest;
import com.stage.recrutementaibackend.dto.UtilisateurRoleRequest;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.service.UtilisateurService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Gestion des comptes utilisateurs : réservée aux administrateurs, car ces
 * opérations permettent de changer le rôle ou de désactiver n'importe quel
 * compte (y compris promouvoir un compte en ADMIN).
 */
@RestController
@RequestMapping("/api/utilisateurs")
@PreAuthorize("hasRole('ADMIN')")
public class  UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurService.getAllUtilisateurs();
    }

    @GetMapping("/{id}")
    public Utilisateur getUtilisateurById(@PathVariable Long id) {
        return utilisateurService.getUtilisateurById(id);
    }

    @PostMapping
    public Utilisateur ajouterUtilisateur(
            @RequestBody Utilisateur utilisateur
    ) {
        return utilisateurService.ajouterUtilisateur(utilisateur);
    }

    @PutMapping("/{id}")
    public Utilisateur modifierUtilisateur(
            @PathVariable Long id,
            @RequestBody Utilisateur utilisateur
    ) {
        return utilisateurService.modifierUtilisateur(id, utilisateur);
    }

    @PatchMapping("/{id}/actif")
    public Utilisateur modifierActif(
            @PathVariable Long id,
            @RequestBody UtilisateurActifRequest request
    ) {
        return utilisateurService.modifierActif(id, request.isActif());
    }

    @PatchMapping("/{id}/role")
    public Utilisateur modifierRole(
            @PathVariable Long id,
            @RequestBody UtilisateurRoleRequest request
    ) {
        return utilisateurService.modifierRole(id, request.getRole());
    }

    @DeleteMapping("/{id}")
    public void supprimerUtilisateur(@PathVariable Long id) {
        utilisateurService.supprimerUtilisateur(id);
    }
}
