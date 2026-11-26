package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.PublicCarrieresDtos.PublicEntrepriseDto;
import com.stage.recrutementaibackend.dto.PublicCarrieresDtos.PublicOffreDto;
import com.stage.recrutementaibackend.service.PublicCarrieresService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Fonctionnalité ajoutée : page publique "Carrières", accessible sans
 * authentification (voir SecurityConfig, .requestMatchers(GET,
 * "/api/public/**").permitAll()). N'expose que des informations déjà
 * publiques par nature (fiche entreprise, offres actives) — jamais les
 * coordonnées de contact internes (voir PublicCarrieresService).
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final PublicCarrieresService publicCarrieresService;

    public PublicController(PublicCarrieresService publicCarrieresService) {
        this.publicCarrieresService = publicCarrieresService;
    }

    @GetMapping("/entreprises/{id}")
    public PublicEntrepriseDto getEntreprise(@PathVariable Long id) {
        return publicCarrieresService.getEntreprisePublique(id);
    }

    @GetMapping("/entreprises/{id}/offres")
    public List<PublicOffreDto> getOffres(@PathVariable Long id) {
        return publicCarrieresService.getOffresPubliques(id);
    }
}
