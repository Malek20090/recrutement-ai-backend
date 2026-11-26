package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.EvaluationCandidatDtos.EvaluationRequest;
import com.stage.recrutementaibackend.dto.EvaluationCandidatDtos.EvaluationResponse;
import com.stage.recrutementaibackend.entity.EvaluationCandidat;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.EvaluationCandidatRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EvaluationCandidatService {

    private final EvaluationCandidatRepository evaluationCandidatRepository;
    private final UtilisateurRepository utilisateurRepository;

    public EvaluationCandidatService(
            EvaluationCandidatRepository evaluationCandidatRepository,
            UtilisateurRepository utilisateurRepository
    ) {
        this.evaluationCandidatRepository = evaluationCandidatRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public List<EvaluationResponse> lister(Long candidatId) {
        return evaluationCandidatRepository.findByCandidatIdOrderByDateCreationDesc(candidatId).stream()
                .map(this::versReponse)
                .toList();
    }

    public EvaluationResponse ajouter(Long candidatId, EvaluationRequest request, Long evaluateurId) {
        verifierNote(request.getCompetencesTechniques(), "competencesTechniques");
        verifierNote(request.getCommunication(), "communication");
        verifierNote(request.getExperience(), "experience");
        verifierNote(request.getMotivation(), "motivation");
        verifierNote(request.getAdequationPoste(), "adequationPoste");

        EvaluationCandidat evaluation = new EvaluationCandidat();
        evaluation.setCandidatId(candidatId);
        evaluation.setEvaluateurId(evaluateurId);
        evaluation.setEvaluateurNom(nomEvaluateur(evaluateurId));
        evaluation.setCompetencesTechniques(request.getCompetencesTechniques());
        evaluation.setCommunication(request.getCommunication());
        evaluation.setExperience(request.getExperience());
        evaluation.setMotivation(request.getMotivation());
        evaluation.setAdequationPoste(request.getAdequationPoste());
        evaluation.setCommentaire(request.getCommentaire());

        return versReponse(evaluationCandidatRepository.save(evaluation));
    }

    public void supprimer(Long evaluationId) {
        if (!evaluationCandidatRepository.existsById(evaluationId)) {
            throw new BusinessException(
                    HttpStatus.NOT_FOUND, "EVALUATION_INTROUVABLE", "Évaluation introuvable avec l'id : " + evaluationId
            );
        }
        evaluationCandidatRepository.deleteById(evaluationId);
    }

    private void verifierNote(Integer valeur, String champ) {
        if (valeur == null || valeur < 1 || valeur > 5) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST, "NOTE_INVALIDE", "Chaque critère doit être noté entre 1 et 5.", champ
            );
        }
    }

    private String nomEvaluateur(Long evaluateurId) {
        if (evaluateurId == null) {
            return null;
        }
        return utilisateurRepository.findById(evaluateurId)
                .map(u -> (u.getPrenom() + " " + u.getNom()).trim())
                .orElse(null);
    }

    private EvaluationResponse versReponse(EvaluationCandidat evaluation) {
        EvaluationResponse reponse = new EvaluationResponse();
        reponse.setId(evaluation.getId());
        reponse.setCandidatId(evaluation.getCandidatId());
        reponse.setEvaluateurNom(evaluation.getEvaluateurNom());
        reponse.setCompetencesTechniques(evaluation.getCompetencesTechniques());
        reponse.setCommunication(evaluation.getCommunication());
        reponse.setExperience(evaluation.getExperience());
        reponse.setMotivation(evaluation.getMotivation());
        reponse.setAdequationPoste(evaluation.getAdequationPoste());
        reponse.setCommentaire(evaluation.getCommentaire());
        reponse.setDateCreation(evaluation.getDateCreation());

        double moyenne = (evaluation.getCompetencesTechniques() + evaluation.getCommunication()
                + evaluation.getExperience() + evaluation.getMotivation() + evaluation.getAdequationPoste()) / 5.0;
        reponse.setMoyenne(Math.round(moyenne * 10) / 10.0);

        return reponse;
    }
}
