package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.CleApiDtos.CleApiCreeeResponse;
import com.stage.recrutementaibackend.dto.CleApiDtos.CleApiResponse;
import com.stage.recrutementaibackend.dto.CleApiDtos.CreerCleApiRequest;
import com.stage.recrutementaibackend.service.CleApiService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin > Paramètres > Intégrations > Clés API développeur — self-service.
 * Comme SecuriteController, aucun rôle particulier n'est requis : chaque
 * utilisateur authentifié gère uniquement ses propres clés (id déduit du
 * token JWT, jamais d'un paramètre client).
 */
@RestController
@RequestMapping("/api/cles-api")
public class CleApiController {

    private final CleApiService cleApiService;

    public CleApiController(CleApiService cleApiService) {
        this.cleApiService = cleApiService;
    }

    @GetMapping
    public List<CleApiResponse> lister(Authentication authentication) {
        return cleApiService.listerCles(currentUserId(authentication));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CleApiCreeeResponse creer(
            Authentication authentication,
            @Valid @RequestBody CreerCleApiRequest request
    ) {
        return cleApiService.creerCle(currentUserId(authentication), request.getNom());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoquer(Authentication authentication, @PathVariable Long id) {
        cleApiService.revoquerCle(currentUserId(authentication), id);
    }

    private Long currentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }
}
