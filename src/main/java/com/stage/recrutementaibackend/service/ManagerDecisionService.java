package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.ManagerDecisionDtos.DecisionHistoriqueDto;
import com.stage.recrutementaibackend.dto.ManagerDecisionDtos.DecisionRequest;
import com.stage.recrutementaibackend.dto.ManagerDecisionDtos.EntretienResumeDto;
import com.stage.recrutementaibackend.dto.ManagerDecisionDtos.FileAttenteItemDto;
import com.stage.recrutementaibackend.dto.OffreDtos.MatchResultDto;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.entity.Entretien;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.EntretienRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/**
 * Fonctionnalité ajoutée : "Décisions manager" (dernière section de l'appli
 * encore en "bientôt disponible"). File d'attente des candidatures en
 * entretien nécessitant une décision finale (Accepté/Refusé), avec le
 * contexte réel de l'entretien (date, notes du recruteur) et le score de
 * matching — jamais de donnée inventée. La décision elle-même (statut +
 * commentaire) est déléguée à CandidatureService#enregistrerDecisionManager,
 * qui réutilise la notification et l'isolation multi-entreprise déjà en
 * place pour tout changement de statut de candidature.
 */
@Service
public class ManagerDecisionService {

    private static final String STATUT_FILE_ATTENTE = "ENTRETIEN";
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final CandidatureRepository candidatureRepository;
    private final EntretienRepository entretienRepository;
    private final CandidatureService candidatureService;
    private final AccesEntrepriseService accesEntrepriseService;

    public ManagerDecisionService(
            CandidatureRepository candidatureRepository,
            EntretienRepository entretienRepository,
            CandidatureService candidatureService,
            AccesEntrepriseService accesEntrepriseService
    ) {
        this.candidatureRepository = candidatureRepository;
        this.entretienRepository = entretienRepository;
        this.candidatureService = candidatureService;
        this.accesEntrepriseService = accesEntrepriseService;
    }

    @Transactional(readOnly = true)
    public List<FileAttenteItemDto> getFileAttente(Authentication authentication) {
        return candidatureService.rechercherParStatut(STATUT_FILE_ATTENTE, authentication)
                .stream()
                .map(this::versFileAttenteItem)
                .toList();
    }

    private FileAttenteItemDto versFileAttenteItem(Candidature candidature) {
        FileAttenteItemDto dto = new FileAttenteItemDto();
        dto.setCandidatureId(candidature.getId());

        Candidat candidat = candidature.getCandidat();
        dto.setCandidatNom(candidat != null ? nomComplet(candidat) : "Candidat");
        dto.setCandidatEmail(candidat != null ? candidat.getEmail() : null);
        dto.setOffreTitre(candidature.getOffre() != null ? candidature.getOffre().getTitre() : "Offre");
        dto.setDateCandidature(candidature.getDateCandidature());

        // calculerMatchSiPossible tourne dans sa propre transaction et avale
        // ses propres exceptions (offre supprimée, profil incomplet...) : la
        // file d'attente reste utilisable sans bloquer sur le score, sans
        // risquer de marquer cette transaction (lecture seule) rollback-only.
        MatchResultDto match = candidatureService.calculerMatchSiPossible(candidature.getId());
        dto.setScore(match != null ? match.getScore() : null);

        List<EntretienResumeDto> entretiens = entretienRepository.findByCandidatureId(candidature.getId())
                .stream()
                .sorted(Comparator.comparing(
                        Entretien::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .map(this::versEntretienResume)
                .toList();
        dto.setEntretiens(entretiens);

        return dto;
    }

    private EntretienResumeDto versEntretienResume(Entretien entretien) {
        EntretienResumeDto dto = new EntretienResumeDto();
        dto.setId(entretien.getId());
        dto.setDateEntretien(entretien.getDateEntretien());
        dto.setHeureDebut(entretien.getHeureDebut());
        dto.setHeureFin(entretien.getHeureFin());
        dto.setType(entretien.getType());
        dto.setLieuOuOutil(entretien.getLieuOuOutil());
        dto.setStatut(entretien.getStatut());
        dto.setNotes(entretien.getNotes());
        return dto;
    }

    public DecisionHistoriqueDto prendreDecision(Authentication authentication, Long candidatureId, DecisionRequest request) {
        String statut = request != null ? request.getStatut() : null;
        String commentaire = request != null ? request.getCommentaire() : null;

        Candidature enregistree = candidatureService.enregistrerDecisionManager(
                candidatureId,
                statut,
                commentaire,
                authentication
        );

        return versHistorique(enregistree);
    }

    @Transactional(readOnly = true)
    public List<DecisionHistoriqueDto> getHistorique(Authentication authentication) {
        Long entrepriseId = accesEntrepriseService.entrepriseConnecte(authentication);

        List<Candidature> candidatures = entrepriseId == null
                ? candidatureRepository.findByDateDecisionManagerIsNotNullOrderByDateDecisionManagerDesc()
                : candidatureRepository
                        .findByOffre_EntrepriseIdAndDateDecisionManagerIsNotNullOrderByDateDecisionManagerDesc(entrepriseId);

        return candidatures.stream().map(this::versHistorique).toList();
    }

    private DecisionHistoriqueDto versHistorique(Candidature candidature) {
        DecisionHistoriqueDto dto = new DecisionHistoriqueDto();
        dto.setCandidatureId(candidature.getId());

        Candidat candidat = candidature.getCandidat();
        dto.setCandidatNom(candidat != null ? nomComplet(candidat) : "Candidat");
        dto.setOffreTitre(candidature.getOffre() != null ? candidature.getOffre().getTitre() : "Offre");
        dto.setStatut(candidature.getStatut());
        dto.setCommentaireManager(candidature.getCommentaireManager());
        dto.setDateDecision(candidature.getDateDecisionManager() != null
                ? candidature.getDateDecisionManager().format(FORMAT_DATE)
                : null);

        return dto;
    }

    private String nomComplet(Candidat candidat) {
        String prenom = candidat.getPrenom() != null ? candidat.getPrenom() : "";
        String nom = candidat.getNom() != null ? candidat.getNom() : "";
        String nomComplet = (prenom + " " + nom).trim();
        return nomComplet.isEmpty() ? "Candidat" : nomComplet;
    }
}
