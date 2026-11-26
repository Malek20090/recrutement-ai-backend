package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.TestTechniqueDtos.BadgeDto;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.CategorieTestResponse;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.ClassementEntryDto;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.DemarrerTestResponse;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.HistoriqueResultatDto;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.ResultatTestResponse;
import com.stage.recrutementaibackend.dto.TestTechniqueDtos.SoumettreTestRequest;
import com.stage.recrutementaibackend.service.TestTechniqueService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tests-techniques")
@PreAuthorize("hasRole('CANDIDAT')")
public class TestTechniqueController {

    private final TestTechniqueService testTechniqueService;

    public TestTechniqueController(TestTechniqueService testTechniqueService) {
        this.testTechniqueService = testTechniqueService;
    }

    @GetMapping("/categories")
    public List<CategorieTestResponse> getCategories(Authentication authentication) {
        return testTechniqueService.getCategories(authentication);
    }

    @PostMapping("/demarrer")
    public DemarrerTestResponse demarrerTest(
            Authentication authentication,
            @RequestParam("categorie") String categorie,
            @RequestParam(value = "niveau", required = false) String niveau
    ) {
        return testTechniqueService.demarrerTest(authentication, categorie, niveau);
    }

    @PostMapping("/soumettre")
    public ResultatTestResponse soumettreTest(Authentication authentication, @RequestBody SoumettreTestRequest request) {
        return testTechniqueService.soumettreTest(authentication, request);
    }

    @GetMapping("/resultats")
    public List<HistoriqueResultatDto> getHistorique(Authentication authentication) {
        return testTechniqueService.getHistorique(authentication);
    }

    @GetMapping("/badges")
    public List<BadgeDto> getBadges(Authentication authentication) {
        return testTechniqueService.getBadges(authentication);
    }

    @GetMapping("/classement")
    public List<ClassementEntryDto> getClassement(Authentication authentication, @RequestParam("categorie") String categorie) {
        return testTechniqueService.getClassement(authentication, categorie);
    }

    @GetMapping("/certificat")
    public ResponseEntity<byte[]> genererCertificat(Authentication authentication, @RequestParam("categorie") String categorie) {
        byte[] pdf = testTechniqueService.genererCertificat(authentication, categorie);

        String nomFichier = "certificat-" + categorie.toLowerCase() + ".pdf";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(nomFichier).build());

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
