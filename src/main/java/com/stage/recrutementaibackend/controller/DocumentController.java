package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.DocumentCandidatDtos.DocumentResponse;
import com.stage.recrutementaibackend.service.DocumentCandidatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@PreAuthorize("hasRole('CANDIDAT')")
public class DocumentController {

    private final DocumentCandidatService documentCandidatService;

    public DocumentController(DocumentCandidatService documentCandidatService) {
        this.documentCandidatService = documentCandidatService;
    }

    @GetMapping
    public List<DocumentResponse> getMesDocuments(Authentication authentication) {
        return documentCandidatService.getMesDocuments(authentication);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse uploaderDocument(
            Authentication authentication,
            @RequestParam("file") MultipartFile file,
            @RequestParam("categorie") String categorie
    ) {
        return documentCandidatService.uploaderDocument(authentication, file, categorie);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerDocument(Authentication authentication, @PathVariable Long id) {
        documentCandidatService.supprimerDocument(authentication, id);
    }
}
