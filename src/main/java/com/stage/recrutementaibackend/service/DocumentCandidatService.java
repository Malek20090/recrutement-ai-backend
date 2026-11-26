package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.DocumentCandidatDtos.DocumentResponse;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.DocumentCandidat;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import com.stage.recrutementaibackend.repository.DocumentCandidatRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Fonctionnalité ajoutée : "Documents" côté candidat (CV, lettre de
 * motivation, diplômes, certificats). Réutilise exactement le mécanisme de
 * stockage déjà en place pour le logo d'entreprise (EntrepriseController) :
 * fichier écrit sur disque sous uploads/documents, servi statiquement par
 * WebConfig via /uploads/**, seules les métadonnées vivent en base.
 */
@Service
public class DocumentCandidatService {

    private static final Set<String> CATEGORIES_VALIDES = Set.of(
            "CV", "LETTRE_MOTIVATION", "DIPLOME", "CERTIFICAT", "AUTRE"
    );

    private static final Map<String, String> EXTENSIONS_AUTORISEES = Map.of(
            "application/pdf", "pdf",
            "application/msword", "doc",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "docx",
            "image/png", "png",
            "image/jpeg", "jpg"
    );

    private static final long TAILLE_MAX_OCTETS = 5L * 1024 * 1024;
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final DocumentCandidatRepository documentCandidatRepository;
    private final CandidatRepository candidatRepository;
    private final Path dossierDocuments;

    public DocumentCandidatService(
            DocumentCandidatRepository documentCandidatRepository,
            CandidatRepository candidatRepository,
            @Value("${app.uploads.dir:uploads}") String dossierUploads
    ) throws IOException {
        this.documentCandidatRepository = documentCandidatRepository;
        this.candidatRepository = candidatRepository;
        this.dossierDocuments = Paths.get(dossierUploads).resolve("documents").toAbsolutePath().normalize();
        Files.createDirectories(this.dossierDocuments);
    }

    public DocumentResponse uploaderDocument(Authentication authentication, MultipartFile file, String categorie) {
        Candidat candidat = trouverCandidat(authentication);

        if (file == null || file.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "FICHIER_VIDE", "Aucun fichier fourni.");
        }

        String extension = EXTENSIONS_AUTORISEES.get(file.getContentType());
        if (extension == null) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "TYPE_NON_SUPPORTE",
                    "Formats acceptés : PDF, DOC, DOCX, PNG, JPG."
            );
        }

        if (file.getSize() > TAILLE_MAX_OCTETS) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "FICHIER_TROP_LOURD", "Le fichier dépasse 5 Mo.");
        }

        String nomFichier = UUID.randomUUID() + "." + extension;

        try {
            Files.copy(file.getInputStream(), dossierDocuments.resolve(nomFichier));
        } catch (IOException exception) {
            throw new RuntimeException("Impossible d'enregistrer le document", exception);
        }

        DocumentCandidat document = new DocumentCandidat();
        document.setCandidatId(candidat.getId());
        document.setCategorie(categorieValide(categorie));
        document.setNomOriginal(nomOriginalNettoye(file.getOriginalFilename()));
        document.setNomFichier(nomFichier);
        document.setUrl("/uploads/documents/" + nomFichier);
        document.setTypeMime(file.getContentType());
        document.setTailleOctets(file.getSize());

        return versReponse(documentCandidatRepository.save(document));
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getMesDocuments(Authentication authentication) {
        Candidat candidat = trouverCandidat(authentication);

        return documentCandidatRepository.findByCandidatIdOrderByDateAjoutDesc(candidat.getId())
                .stream()
                .map(this::versReponse)
                .toList();
    }

    public void supprimerDocument(Authentication authentication, Long id) {
        Candidat candidat = trouverCandidat(authentication);

        DocumentCandidat document = documentCandidatRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable."));

        if (!document.getCandidatId().equals(candidat.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé à ce document.");
        }

        try {
            Files.deleteIfExists(dossierDocuments.resolve(document.getNomFichier()));
        } catch (IOException ignoree) {
            // Le fichier physique a peut-être déjà disparu du disque ; on ne
            // bloque pas la suppression de l'enregistrement pour autant.
        }

        documentCandidatRepository.deleteById(id);
    }

    private Candidat trouverCandidat(Authentication authentication) {
        Long utilisateurId = Long.parseLong(authentication.getName());
        return candidatRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "CANDIDAT_INTROUVABLE",
                        "Profil candidat introuvable pour cet utilisateur."
                ));
    }

    private String categorieValide(String categorie) {
        return categorie != null && CATEGORIES_VALIDES.contains(categorie.toUpperCase())
                ? categorie.toUpperCase()
                : "AUTRE";
    }

    private String nomOriginalNettoye(String nom) {
        return nom == null || nom.isBlank() ? "document" : nom.trim();
    }

    private DocumentResponse versReponse(DocumentCandidat document) {
        DocumentResponse reponse = new DocumentResponse();
        reponse.setId(document.getId());
        reponse.setCategorie(document.getCategorie());
        reponse.setNomOriginal(document.getNomOriginal());
        reponse.setUrl(document.getUrl());
        reponse.setTypeMime(document.getTypeMime());
        reponse.setTailleOctets(document.getTailleOctets());
        reponse.setDateAjout(document.getDateAjout() != null ? document.getDateAjout().format(FORMAT_DATE) : null);
        return reponse;
    }
}
