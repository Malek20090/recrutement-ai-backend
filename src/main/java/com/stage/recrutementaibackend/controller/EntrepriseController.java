package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.EntrepriseDtos.EntrepriseDetailDto;
import com.stage.recrutementaibackend.dto.EntrepriseDtos.EntrepriseStatsDto;
import com.stage.recrutementaibackend.dto.EntrepriseDtos.EntrepriseSummaryDto;
import com.stage.recrutementaibackend.dto.EntrepriseDtos.EntrepriseUpsertRequest;
import com.stage.recrutementaibackend.dto.EntrepriseDtos.PageDto;
import com.stage.recrutementaibackend.dto.EntrepriseDtos.SecteurStatDto;
import com.stage.recrutementaibackend.dto.OffreDtos.OffreResponse;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.service.EntrepriseService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/entreprises")
public class EntrepriseController {

    private static final Map<String, String> EXTENSIONS_AUTORISEES = Map.of(
            "image/png", "png",
            "image/jpeg", "jpg",
            "image/webp", "webp"
    );

    private static final long TAILLE_MAX_OCTETS = 2L * 1024 * 1024;

    private final EntrepriseService entrepriseService;
    private final Path dossierUploads;

    public EntrepriseController(
            EntrepriseService entrepriseService,
            @Value("${app.uploads.dir:uploads}") String dossierUploads
    ) throws IOException {
        this.entrepriseService = entrepriseService;
        this.dossierUploads = Paths.get(dossierUploads).toAbsolutePath().normalize();
        Files.createDirectories(this.dossierUploads);
    }

    @GetMapping
    public PageDto<EntrepriseSummaryDto> rechercher(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String secteur,
            @RequestParam(required = false) String taille,
            @RequestParam(required = false) String localisation,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false, defaultValue = "recentes") String tri,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        return entrepriseService.rechercher(search, secteur, taille, localisation, statut, tri, page, size);
    }

    @GetMapping("/stats")
    public EntrepriseStatsDto getStats() {
        return entrepriseService.getStats();
    }

    @GetMapping("/secteurs")
    public List<SecteurStatDto> getSecteurs() {
        return entrepriseService.getSecteurs();
    }

    @GetMapping("/suivies")
    public List<EntrepriseSummaryDto> getSuivies(Authentication authentication) {
        return entrepriseService.getSuivies(currentUserId(authentication));
    }

    @GetMapping("/mon-entreprise")
    public EntrepriseDetailDto getMonEntreprise(Authentication authentication) {
        return entrepriseService.getMonEntreprise(currentUserId(authentication));
    }

    @PostMapping("/mon-entreprise")
    public EntrepriseDetailDto creerMonEntreprise(
            Authentication authentication,
            @RequestBody EntrepriseUpsertRequest request
    ) {
        return entrepriseService.creerPourRecruteur(currentUserId(authentication), request);
    }

    @PutMapping("/mon-entreprise")
    public EntrepriseDetailDto modifierMonEntreprise(
            Authentication authentication,
            @RequestBody EntrepriseUpsertRequest request
    ) {
        return entrepriseService.modifierMonEntreprise(currentUserId(authentication), request);
    }

    @GetMapping("/{id}")
    public EntrepriseDetailDto getEntreprise(Authentication authentication, @PathVariable Long id) {
        Long utilisateurId = authentication != null ? currentUserId(authentication) : null;
        return entrepriseService.getDetail(id, utilisateurId);
    }

    @GetMapping("/{id}/offres")
    public List<OffreResponse> getOffres(@PathVariable Long id) {
        return entrepriseService.getOffres(id);
    }

    @PostMapping
    public EntrepriseDetailDto creer(@RequestBody EntrepriseUpsertRequest request) {
        return entrepriseService.creer(request);
    }

    @PutMapping("/{id}")
    public EntrepriseDetailDto modifier(
            @PathVariable Long id,
            @RequestBody EntrepriseUpsertRequest request
    ) {
        return entrepriseService.modifier(id, request);
    }

    @PostMapping("/{id}/follow")
    public void suivre(Authentication authentication, @PathVariable Long id) {
        entrepriseService.suivre(currentUserId(authentication), id);
    }

    @DeleteMapping("/{id}/follow")
    public void neplusSuivre(Authentication authentication, @PathVariable Long id) {
        entrepriseService.neplusSuivre(currentUserId(authentication), id);
    }

    @PostMapping(value = "/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> uploaderLogo(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "FICHIER_VIDE", "Aucun fichier fourni.");
        }

        String extension = EXTENSIONS_AUTORISEES.get(file.getContentType());
        if (extension == null) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "TYPE_NON_SUPPORTE",
                    "Formats acceptés : PNG, JPG, WEBP."
            );
        }

        if (file.getSize() > TAILLE_MAX_OCTETS) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "FICHIER_TROP_LOURD", "Le fichier dépasse 2 Mo.");
        }

        String nomFichier = UUID.randomUUID() + "." + extension;

        try {
            Files.copy(file.getInputStream(), dossierUploads.resolve(nomFichier));
        } catch (IOException exception) {
            throw new RuntimeException("Impossible d'enregistrer le logo", exception);
        }

        return Map.of("url", "/uploads/" + nomFichier);
    }

    private Long currentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }
}
