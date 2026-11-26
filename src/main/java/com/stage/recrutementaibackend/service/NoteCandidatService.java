package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.NoteCandidatDtos.NoteRequest;
import com.stage.recrutementaibackend.dto.NoteCandidatDtos.NoteResponse;
import com.stage.recrutementaibackend.entity.NoteCandidat;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.NoteCandidatRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoteCandidatService {

    private final NoteCandidatRepository noteCandidatRepository;
    private final UtilisateurRepository utilisateurRepository;

    public NoteCandidatService(
            NoteCandidatRepository noteCandidatRepository,
            UtilisateurRepository utilisateurRepository
    ) {
        this.noteCandidatRepository = noteCandidatRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public List<NoteResponse> lister(Long candidatId) {
        return noteCandidatRepository.findByCandidatIdOrderByDateCreationDesc(candidatId).stream()
                .map(this::versReponse)
                .toList();
    }

    public NoteResponse ajouter(Long candidatId, NoteRequest request, Long auteurId) {
        verifierContenu(request);

        NoteCandidat note = new NoteCandidat();
        note.setCandidatId(candidatId);
        note.setAuteurId(auteurId);
        note.setAuteurNom(nomAuteur(auteurId));
        note.setContenu(request.getContenu());

        return versReponse(noteCandidatRepository.save(note));
    }

    public NoteResponse modifier(Long noteId, NoteRequest request) {
        verifierContenu(request);

        NoteCandidat note = trouver(noteId);
        note.setContenu(request.getContenu());
        note.setDateModification(LocalDateTime.now());

        return versReponse(noteCandidatRepository.save(note));
    }

    public void supprimer(Long noteId) {
        if (!noteCandidatRepository.existsById(noteId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "NOTE_INTROUVABLE", "Note introuvable avec l'id : " + noteId);
        }
        noteCandidatRepository.deleteById(noteId);
    }

    private void verifierContenu(NoteRequest request) {
        if (request.getContenu() == null || request.getContenu().isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "CONTENU_REQUIS", "Le contenu de la note est obligatoire.");
        }
    }

    private NoteCandidat trouver(Long noteId) {
        return noteCandidatRepository.findById(noteId)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "NOTE_INTROUVABLE", "Note introuvable avec l'id : " + noteId
                ));
    }

    private String nomAuteur(Long auteurId) {
        if (auteurId == null) {
            return null;
        }
        return utilisateurRepository.findById(auteurId)
                .map(u -> (u.getPrenom() + " " + u.getNom()).trim())
                .orElse(null);
    }

    private NoteResponse versReponse(NoteCandidat note) {
        NoteResponse reponse = new NoteResponse();
        reponse.setId(note.getId());
        reponse.setCandidatId(note.getCandidatId());
        reponse.setAuteurNom(note.getAuteurNom());
        reponse.setContenu(note.getContenu());
        reponse.setDateCreation(note.getDateCreation());
        reponse.setDateModification(note.getDateModification());
        return reponse;
    }
}
