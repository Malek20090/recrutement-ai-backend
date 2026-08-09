package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.CvDtos.CvProfilRequest;
import com.stage.recrutementaibackend.dto.CvDtos.CvProfilResponse;
import com.stage.recrutementaibackend.service.CvProfilService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cv-profil")
public class CvProfilController {

    private final CvProfilService cvProfilService;

    public CvProfilController(CvProfilService cvProfilService) {
        this.cvProfilService = cvProfilService;
    }

    @GetMapping
    public CvProfilResponse getMonCv(Authentication authentication) {
        return cvProfilService.getOrCreate(currentUserId(authentication));
    }

    @PutMapping
    public CvProfilResponse enregistrer(
            Authentication authentication,
            @RequestBody CvProfilRequest request
    ) {
        return cvProfilService.enregistrer(currentUserId(authentication), request);
    }

    private Long currentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }
}
