package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.SecuriteDtos.ChangerMotDePasseRequest;
import com.stage.recrutementaibackend.dto.SecuriteDtos.CompteSecuriteResponse;
import com.stage.recrutementaibackend.dto.SecuriteDtos.EvenementConnexionResponse;
import com.stage.recrutementaibackend.service.SecuriteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin > Paramètres > Sécurité — self-service. Toutes les routes sont
 * scopées sur l'utilisateur authentifié (l'id vient du token JWT, jamais
 * d'un paramètre client) : aucun rôle particulier n'est requis, n'importe
 * quel compte connecté peut gérer son propre mot de passe et consulter son
 * propre historique de connexion.
 */
@RestController
@RequestMapping("/api/securite")
public class SecuriteController {

    private final SecuriteService securiteService;

    public SecuriteController(SecuriteService securiteService) {
        this.securiteService = securiteService;
    }

    @GetMapping("/compte")
    public CompteSecuriteResponse getCompte(Authentication authentication) {
        return securiteService.getCompteSecurite(currentUserId(authentication));
    }

    @PostMapping("/changer-mot-de-passe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changerMotDePasse(
            Authentication authentication,
            @Valid @RequestBody ChangerMotDePasseRequest request
    ) {
        securiteService.changerMotDePasse(currentUserId(authentication), request);
    }

    @GetMapping("/activite")
    public List<EvenementConnexionResponse> getActivite(Authentication authentication) {
        return securiteService.getHistoriqueConnexions(currentUserId(authentication));
    }

    private Long currentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }
}
