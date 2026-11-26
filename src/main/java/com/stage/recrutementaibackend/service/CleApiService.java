package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.CleApiDtos.CleApiCreeeResponse;
import com.stage.recrutementaibackend.dto.CleApiDtos.CleApiResponse;
import com.stage.recrutementaibackend.entity.CleApi;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.CleApiRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Admin > Paramètres > Intégrations > Clés API développeur — self-service.
 *
 * La clé en clair n'est générée qu'à la création et retournée une seule
 * fois ({@link #creerCle}) : seule son empreinte SHA-256 est conservée en
 * base (recherche en O(1) par {@link #utilisateurPourCle}, utilisé par
 * ApiKeyAuthenticationFilter pour authentifier une requête avec l'en-tête
 * X-Api-Key). Impossible de la retrouver ou de l'afficher à nouveau après
 * coup — si l'utilisateur l'a perdue, il doit en générer une nouvelle.
 */
@Service
public class CleApiService {

    private static final String PREFIXE_CLE = "rec_";
    private static final int LONGUEUR_ALEATOIRE_OCTETS = 32;
    private static final int LONGUEUR_PREFIXE_AFFICHE = 12;

    private final CleApiRepository cleApiRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public CleApiService(CleApiRepository cleApiRepository, UtilisateurRepository utilisateurRepository) {
        this.cleApiRepository = cleApiRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public List<CleApiResponse> listerCles(Long utilisateurId) {
        return cleApiRepository.findByUtilisateurIdOrderByDateCreationDesc(utilisateurId).stream()
                .map(this::versReponse)
                .collect(Collectors.toList());
    }

    public CleApiCreeeResponse creerCle(Long utilisateurId, String nom) {
        String cleEnClair = genererCleAleatoire();
        String hash = hacher(cleEnClair);

        CleApi cle = new CleApi();
        cle.setUtilisateurId(utilisateurId);
        cle.setNom(nom);
        cle.setPrefixe(cleEnClair.substring(0, Math.min(LONGUEUR_PREFIXE_AFFICHE, cleEnClair.length())));
        cle.setHash(hash);
        cle.setActif(true);

        CleApi enregistree = cleApiRepository.save(cle);
        return new CleApiCreeeResponse(versReponse(enregistree), cleEnClair);
    }

    public void revoquerCle(Long utilisateurId, Long cleId) {
        CleApi cle = cleApiRepository.findById(cleId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "CLE_API_INTROUVABLE", "Clé API introuvable."));

        if (!cle.getUtilisateurId().equals(utilisateurId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "CLE_API_INTROUVABLE", "Clé API introuvable.");
        }

        cle.setActif(false);
        cleApiRepository.save(cle);
    }

    /**
     * Utilisé par ApiKeyAuthenticationFilter : retrouve l'utilisateur
     * propriétaire d'une clé encore active à partir de la clé en clair
     * fournie dans l'en-tête X-Api-Key, et met à jour sa date de dernière
     * utilisation. Retourne vide si la clé est inconnue, révoquée, ou si
     * l'utilisateur associé n'existe plus.
     */
    public Optional<Utilisateur> utilisateurPourCle(String cleEnClair) {
        if (cleEnClair == null || cleEnClair.isBlank()) {
            return Optional.empty();
        }

        String hash = hacher(cleEnClair);
        Optional<CleApi> cleTrouvee = cleApiRepository.findByHashAndActifTrue(hash);
        if (cleTrouvee.isEmpty()) {
            return Optional.empty();
        }

        CleApi cle = cleTrouvee.get();
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(cle.getUtilisateurId());
        if (utilisateur.isEmpty()) {
            return Optional.empty();
        }

        cle.setDateDerniereUtilisation(LocalDateTime.now());
        cleApiRepository.save(cle);

        return utilisateur;
    }

    private CleApiResponse versReponse(CleApi cle) {
        return new CleApiResponse(
                cle.getId(),
                cle.getNom(),
                cle.getPrefixe(),
                cle.getDateCreation(),
                cle.getDateDerniereUtilisation(),
                cle.isActif()
        );
    }

    private String genererCleAleatoire() {
        byte[] octets = new byte[LONGUEUR_ALEATOIRE_OCTETS];
        secureRandom.nextBytes(octets);
        return PREFIXE_CLE + Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
    }

    private String hacher(String valeur) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] resultat = digest.digest(valeur.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexadecimal = new StringBuilder(resultat.length * 2);
            for (byte octet : resultat) {
                hexadecimal.append(String.format("%02x", octet));
            }
            return hexadecimal.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible.", e);
        }
    }
}
