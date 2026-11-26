package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Isolation multi-entreprise (fonctionnalité ajoutée) : un recruteur ou un
 * manager ne doit voir et modifier que les offres, candidatures et fiches
 * candidats rattachées à SA PROPRE entreprise — jamais celles d'une autre
 * entreprise cliente de la plateforme. Avant cette fonctionnalité, les
 * listes (offres, candidatures, candidats) étaient renvoyées sans aucun
 * filtre (findAll()), ce qui n'est pas réaliste pour une application
 * multi-entreprises : voir OffreService, CandidatureService, CandidatService.
 * <p>
 * Seul le rôle ADMIN (administrateur de la plateforme, non rattaché à une
 * entreprise) garde un accès complet, tout comme un compte recruteur/manager
 * qui n'a pas encore rattaché d'entreprise (voir EntrepriseController
 * "mon-entreprise") : dans ce cas on ne peut pas filtrer, donc on préserve le
 * comportement historique plutôt que de tout masquer.
 * <p>
 * Centralisé ici plutôt que dupliqué dans les trois services concernés.
 */
@Service
public class AccesEntrepriseService {

    private final UtilisateurRepository utilisateurRepository;

    public AccesEntrepriseService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    public boolean estAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(autorite -> "ROLE_ADMIN".equals(autorite.getAuthority()));
    }

    /**
     * Entreprise de l'utilisateur connecté à utiliser comme filtre, ou null
     * si aucun filtre ne doit s'appliquer (non authentifié, ADMIN, ou compte
     * sans entreprise rattachée).
     */
    public Long entrepriseConnecte(Authentication authentication) {
        if (authentication == null || estAdmin(authentication)) {
            return null;
        }

        Long utilisateurId;
        try {
            utilisateurId = Long.parseLong(authentication.getName());
        } catch (NumberFormatException ex) {
            return null;
        }

        return utilisateurRepository.findById(utilisateurId)
                .map(Utilisateur::getEntrepriseId)
                .orElse(null);
    }

    /**
     * true si l'utilisateur connecté a le droit de voir/modifier une
     * ressource rattachée à entrepriseIdCible : toujours vrai pour ADMIN et
     * pour un compte sans entreprise rattachée (comportement historique
     * préservé), sinon seulement si les deux entreprises correspondent.
     */
    public boolean appartient(Authentication authentication, Long entrepriseIdCible) {
        Long entrepriseConnecte = entrepriseConnecte(authentication);

        if (entrepriseConnecte == null) {
            return true;
        }

        return entrepriseIdCible != null && entrepriseConnecte.equals(entrepriseIdCible);
    }

    /** Lève une 403 si {@link #appartient} renvoie false. */
    public void verifierAppartenance(Authentication authentication, Long entrepriseIdCible) {
        if (!appartient(authentication, entrepriseIdCible)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cette ressource appartient à une autre entreprise."
            );
        }
    }
}
