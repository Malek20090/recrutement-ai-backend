package com.stage.recrutementaibackend.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.stage.recrutementaibackend.dto.OffreDtos.MatchResultDto;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.entity.Entreprise;
import com.stage.recrutementaibackend.entity.NotificationPriority;
import com.stage.recrutementaibackend.entity.NotificationType;
import com.stage.recrutementaibackend.entity.Offre;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.EntrepriseRepository;
import com.stage.recrutementaibackend.repository.OffreRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class CandidatureService {

    private static final DateTimeFormatter FORMAT_DATE_LETTRE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH);

    private final CandidatureRepository candidatureRepository;
    private final CandidatRepository candidatRepository;
    private final OffreRepository offreRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final OffreService offreService;
    private final NotificationService notificationService;
    private final AccesEntrepriseService accesEntrepriseService;
    private final SecurityAuditService securityAuditService;

    public CandidatureService(
            CandidatureRepository candidatureRepository,
            CandidatRepository candidatRepository,
            OffreRepository offreRepository,
            EntrepriseRepository entrepriseRepository,
            OffreService offreService,
            NotificationService notificationService,
            AccesEntrepriseService accesEntrepriseService,
            SecurityAuditService securityAuditService
    ) {
        this.candidatureRepository = candidatureRepository;
        this.candidatRepository = candidatRepository;
        this.offreRepository = offreRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.offreService = offreService;
        this.notificationService = notificationService;
        this.accesEntrepriseService = accesEntrepriseService;
        this.securityAuditService = securityAuditService;
    }

    /**
     * Fonctionnalité ajoutée (isolation multi-entreprise) : un recruteur ou
     * un manager ne voit que les candidatures reçues sur les offres de sa
     * propre entreprise, jamais celles des autres entreprises clientes de la
     * plateforme — voir {@link AccesEntrepriseService}. ADMIN et les comptes
     * sans entreprise rattachée gardent le comportement historique (tout).
     */
    public List<Candidature> getAllCandidatures(Authentication authentication) {
        Long entrepriseId = accesEntrepriseService.entrepriseConnecte(authentication);

        if (entrepriseId == null) {
            return candidatureRepository.findAll();
        }

        return candidatureRepository.findByOffre_EntrepriseId(entrepriseId);
    }

    @Transactional(readOnly = true)
    public Candidature getCandidatureById(Long id) {
        return candidatureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable avec l'id : " + id
                ));
    }

    public Candidature ajouterCandidature(Candidature candidature, Authentication authentication) {
        if (authentication != null && estRoleCandidat(authentication)) {
            Long utilisateurId = Long.parseLong(authentication.getName());
            Candidat candidatCourant = candidatRepository.findByUtilisateurId(utilisateurId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Profil candidat introuvable pour cet utilisateur."
                    ));
            candidature.setCandidat(candidatCourant);
        }

        rattacherRelations(candidature);

        if (candidature.getCandidat() != null && candidature.getOffre() != null) {
            boolean dejaPostule = candidatureRepository.findByCandidatId(candidature.getCandidat().getId())
                    .stream()
                    .anyMatch(existante -> existante.getOffre() != null
                            && existante.getOffre().getId().equals(candidature.getOffre().getId()));

            if (dejaPostule) {
                throw new BusinessException(
                        HttpStatus.CONFLICT,
                        "CANDIDATURE_EXISTANTE",
                        "Vous avez déjà postulé à cette offre."
                );
            }
        }

        if (candidature.getDateCandidature() == null ||
                candidature.getDateCandidature().isBlank()) {
            candidature.setDateCandidature(LocalDate.now().toString());
        }

        if (candidature.getStatut() == null || candidature.getStatut().isBlank()) {
            candidature.setStatut("NOUVELLE");
        }

        Candidature enregistree = candidatureRepository.save(candidature);
        notifierNouvelleCandidature(enregistree);

        return enregistree;
    }

    /**
     * PHASE 2 : prévient l'équipe de recrutement (recruteurs/managers) de
     * l'entreprise propriétaire de l'offre qu'une nouvelle candidature vient
     * d'être reçue. N'envoie rien si l'offre n'a pas d'entreprise rattachée.
     */
    private void notifierNouvelleCandidature(Candidature candidature) {
        Offre offre = candidature.getOffre();

        if (offre == null || offre.getEntrepriseId() == null) {
            return;
        }

        String nomCandidat = candidature.getCandidat() != null
                ? (candidature.getCandidat().getPrenom() + " " + candidature.getCandidat().getNom()).trim()
                : "Un candidat";

        notificationService.notifierEntreprise(
                offre.getEntrepriseId(),
                NotificationType.CANDIDATURE,
                NotificationPriority.NORMAL,
                "Nouvelle candidature reçue",
                nomCandidat + " a postulé à l'offre \"" + offre.getTitre() + "\".",
                "/recruteur/candidatures",
                candidature.getCandidat() != null ? candidature.getCandidat().getId() : null,
                candidature.getId(),
                offre.getId(),
                null,
                false,
                "CANDIDATURE_NOUVELLE_" + candidature.getId()
        );
    }

    public Candidature modifierCandidature(
            Long id,
            Candidature candidatureModifiee,
            Authentication authentication
    ) {
        Candidature candidatureExistante = getCandidatureById(id);
        verifierAppartenanceCandidature(candidatureExistante, authentication);

        candidatureExistante.setCandidat(candidatureModifiee.getCandidat());
        candidatureExistante.setOffre(candidatureModifiee.getOffre());
        candidatureExistante.setDateCandidature(
                candidatureModifiee.getDateCandidature()
        );
        candidatureExistante.setStatut(candidatureModifiee.getStatut());

        rattacherRelations(candidatureExistante);

        return candidatureRepository.save(candidatureExistante);
    }

    public Candidature modifierStatut(Long id, String statut, Authentication authentication) {
        if (statut == null || statut.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le champ statut est obligatoire"
            );
        }

        Candidature candidature = getCandidatureById(id);
        verifierAppartenanceCandidature(candidature, authentication);
        candidature.setStatut(statut);

        Long utilisateurConnecteId = idUtilisateurConnecte(authentication);
        if (utilisateurConnecteId != null) {
            candidature.setTraiteParId(utilisateurConnecteId);
        }

        Candidature enregistree = candidatureRepository.save(candidature);
        notifierChangementStatut(enregistree, statut);
        securityAuditService.enregistrerAction(
                utilisateurConnecteId,
                "CANDIDATURE_STATUT_MODIFIE",
                "CANDIDATURE",
                enregistree.getId(),
                "Nouveau statut : " + statut
        );

        return enregistree;
    }

    /** Statuts valides pour une décision manager (voir enregistrerDecisionManager). */
    private static final Set<String> STATUTS_DECISION_MANAGER = Set.of("ACCEPTEE", "REFUSEE");
    private static final int COMMENTAIRE_MANAGER_MAX = 1000;

    /**
     * Fonctionnalité ajoutée : "Décisions manager". Réutilise modifierStatut
     * (isolation multi-entreprise, notification au candidat, audit du
     * changement de statut) puis complète avec le commentaire/justification
     * et la date de la décision, propres au manager — jamais mélangés avec un
     * simple changement de statut fait par un recruteur.
     */
    public Candidature enregistrerDecisionManager(
            Long id,
            String statut,
            String commentaire,
            Authentication authentication
    ) {
        if (statut == null || !STATUTS_DECISION_MANAGER.contains(statut.trim().toUpperCase(Locale.ROOT))) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "STATUT_DECISION_INVALIDE",
                    "La décision doit être ACCEPTEE ou REFUSEE."
            );
        }
        String statutValide = statut.trim().toUpperCase(Locale.ROOT);

        Candidature candidatureActuelle = getCandidatureById(id);
        if (!"ENTRETIEN".equalsIgnoreCase(candidatureActuelle.getStatut())) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "CANDIDATURE_NON_ELIGIBLE",
                    "Cette candidature n'est plus en attente d'une décision manager."
            );
        }

        String commentaireNettoye = commentaire != null ? commentaire.trim() : null;
        if (commentaireNettoye != null && commentaireNettoye.length() > COMMENTAIRE_MANAGER_MAX) {
            commentaireNettoye = commentaireNettoye.substring(0, COMMENTAIRE_MANAGER_MAX);
        }
        if (commentaireNettoye != null && commentaireNettoye.isBlank()) {
            commentaireNettoye = null;
        }

        Candidature miseAJour = modifierStatut(id, statutValide, authentication);
        miseAJour.setCommentaireManager(commentaireNettoye);
        miseAJour.setDateDecisionManager(LocalDateTime.now());
        Candidature enregistree = candidatureRepository.save(miseAJour);

        securityAuditService.enregistrerAction(
                idUtilisateurConnecte(authentication),
                "CANDIDATURE_DECISION_MANAGER",
                "CANDIDATURE",
                enregistree.getId(),
                "Décision : " + statutValide + (commentaireNettoye != null ? " — " + commentaireNettoye : "")
        );

        return enregistree;
    }

    /**
     * Fonctionnalité ajoutée : lettre d'offre PDF téléchargeable pour une
     * candidature ACCEPTEE (recrutement réel, pas un simple test). Accessible
     * au recruteur/manager propriétaire de l'entreprise ET au candidat
     * concerné (c'est sa propre lettre) — jamais à un tiers. Ne génère
     * jamais de contenu inventé : si la date de décision ou certains champs
     * de l'offre sont absents, ils sont simplement omis du document.
     */
    @Transactional(readOnly = true)
    public byte[] genererLettreOffre(Long candidatureId, Authentication authentication) {
        Candidature candidature = getCandidatureById(candidatureId);

        if (!estProprietaire(authentication, candidature)) {
            accesEntrepriseService.verifierAppartenance(
                    authentication,
                    candidature.getOffre() != null ? candidature.getOffre().getEntrepriseId() : null
            );
        }

        if (!"ACCEPTEE".equalsIgnoreCase(candidature.getStatut())) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "CANDIDATURE_NON_ACCEPTEE",
                    "La lettre d'offre n'est disponible que pour une candidature acceptée."
            );
        }

        Candidat candidat = candidature.getCandidat();
        String nomCandidat = ((candidat != null && candidat.getPrenom() != null ? candidat.getPrenom() : "")
                + " " + (candidat != null && candidat.getNom() != null ? candidat.getNom() : "")).trim();
        if (nomCandidat.isEmpty()) {
            nomCandidat = "Candidat";
        }

        Offre offre = candidature.getOffre();
        String offreTitre = offre != null && offre.getTitre() != null ? offre.getTitre() : "le poste proposé";
        String ville = offre != null ? offre.getVille() : null;
        String typeContrat = offre != null ? offre.getTypeContrat() : null;

        String entrepriseNom = null;
        if (offre != null && offre.getEntrepriseId() != null) {
            entrepriseNom = entrepriseRepository.findById(offre.getEntrepriseId())
                    .map(Entreprise::getNom)
                    .orElse(null);
        }
        if (entrepriseNom == null && offre != null) {
            entrepriseNom = offre.getEntreprise();
        }
        if (entrepriseNom == null || entrepriseNom.isBlank()) {
            entrepriseNom = "l'entreprise";
        }

        String dateDecisionFormatee = candidature.getDateDecisionManager() != null
                ? candidature.getDateDecisionManager().format(FORMAT_DATE_LETTRE)
                : null;

        return construirePdfLettreOffre(
                nomCandidat,
                offreTitre,
                entrepriseNom,
                ville,
                typeContrat,
                dateDecisionFormatee,
                candidature.getCommentaireManager()
        );
    }

    private byte[] construirePdfLettreOffre(
            String nomCandidat,
            String offreTitre,
            String entrepriseNom,
            String ville,
            String typeContrat,
            String dateDecisionFormatee,
            String commentaireManager
    ) {
        Document document = new Document(PageSize.A4, 56, 56, 64, 64);
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, sortie);
            document.open();

            Color couleurPrimaire = new Color(37, 99, 235);
            Color couleurTexte = new Color(30, 41, 59);
            Color couleurTexteClair = new Color(100, 116, 139);

            Font policeEntete = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, couleurTexteClair);
            Font policeTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Font.BOLD, couleurPrimaire);
            Font policeCorps = FontFactory.getFont(FontFactory.HELVETICA, 12, Font.NORMAL, couleurTexte);
            Font policeCorpsGras = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Font.BOLD, couleurTexte);
            Font policePied = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10, Font.ITALIC, couleurTexteClair);

            Paragraph entete = new Paragraph("PLATEFORME DE RECRUTEMENT IA", policeEntete);
            entete.setSpacingAfter(24);
            document.add(entete);

            Paragraph titre = new Paragraph("Lettre d'offre d'emploi", policeTitre);
            titre.setSpacingAfter(28);
            document.add(titre);

            Paragraph salutation = new Paragraph("À l'attention de " + nomCandidat + ",", policeCorpsGras);
            salutation.setSpacingAfter(16);
            document.add(salutation);

            Paragraph corps = new Paragraph(
                    "Nous avons le plaisir de vous confirmer que votre candidature au poste de \""
                            + offreTitre + "\" au sein de " + entrepriseNom
                            + " a été retenue à l'issue du processus de recrutement.",
                    policeCorps
            );
            corps.setSpacingAfter(20);
            corps.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(corps);

            Paragraph details = new Paragraph();
            details.add(ligneDetail("Poste proposé", offreTitre, policeCorpsGras, policeCorps));
            if (ville != null && !ville.isBlank()) {
                details.add(ligneDetail("Lieu", ville, policeCorpsGras, policeCorps));
            }
            if (typeContrat != null && !typeContrat.isBlank()) {
                details.add(ligneDetail("Type de contrat", typeContrat, policeCorpsGras, policeCorps));
            }
            if (dateDecisionFormatee != null) {
                details.add(ligneDetail("Date de la décision", dateDecisionFormatee, policeCorpsGras, policeCorps));
            }
            details.setSpacingAfter(20);
            document.add(details);

            if (commentaireManager != null && !commentaireManager.isBlank()) {
                Paragraph note = new Paragraph(
                        "Note de l'équipe de recrutement : " + commentaireManager,
                        policeCorps
                );
                note.setSpacingAfter(20);
                document.add(note);
            }

            Paragraph cloture = new Paragraph(
                    "Nous vous souhaitons la bienvenue et reviendrons vers vous prochainement pour "
                            + "finaliser les modalités d'intégration.",
                    policeCorps
            );
            cloture.setSpacingAfter(40);
            cloture.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(cloture);

            Paragraph signature = new Paragraph("L'équipe recrutement — " + entrepriseNom, policeCorpsGras);
            document.add(signature);

            Paragraph pied = new Paragraph(
                    "Document généré automatiquement par la Plateforme de Recrutement IA.",
                    policePied
            );
            pied.setSpacingBefore(50);
            document.add(pied);

            document.close();
        } catch (com.lowagie.text.DocumentException exception) {
            throw new RuntimeException("Impossible de générer la lettre d'offre PDF", exception);
        }

        return sortie.toByteArray();
    }

    private Paragraph ligneDetail(String label, String valeur, Font policeLabel, Font policeValeur) {
        Paragraph ligne = new Paragraph();
        ligne.add(new com.lowagie.text.Phrase(label + " : ", policeLabel));
        ligne.add(new com.lowagie.text.Phrase(valeur, policeValeur));
        return ligne;
    }

    private Long idUtilisateurConnecte(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /**
     * PHASE 2 : prévient le candidat que le statut de sa candidature a
     * changé. Priorité IMPORTANT pour les statuts qui appellent une action
     * ou une réaction de sa part (entretien programmé, réponse finale).
     */
    private void notifierChangementStatut(Candidature candidature, String statut) {
        if (candidature.getCandidat() == null) {
            return;
        }

        Long destinataireId = candidature.getCandidat().getUtilisateurId();

        if (destinataireId == null) {
            return;
        }

        String statutNorm = statut.trim().toUpperCase(Locale.ROOT);
        NotificationPriority priorite =
                statutNorm.equals("ENTRETIEN") || statutNorm.equals("ACCEPTEE") || statutNorm.equals("REFUSEE")
                        ? NotificationPriority.IMPORTANT
                        : NotificationPriority.NORMAL;

        String titreOffre = candidature.getOffre() != null ? candidature.getOffre().getTitre() : "une offre";

        notificationService.notifierUtilisateur(
                destinataireId,
                NotificationType.CANDIDATURE,
                priorite,
                "Mise à jour de votre candidature",
                "Le statut de votre candidature pour \"" + titreOffre + "\" est maintenant : " + statut + ".",
                "/candidat/mes-candidatures",
                null,
                candidature.getId(),
                candidature.getOffre() != null ? candidature.getOffre().getId() : null,
                null,
                false,
                "CANDIDATURE_STATUT_" + candidature.getId() + "_" + statutNorm
        );
    }

    @Transactional(readOnly = true)
    public List<Candidature> getCandidaturesParCandidat(Long candidatId) {
        return candidatureRepository.findByCandidatId(candidatId);
    }

    /**
     * Correctif : "Mes candidatures" (espace candidat) appelait auparavant
     * GET /api/candidatures (getAllCandidatures), réservé aux rôles
     * RECRUTEUR/MANAGER/ADMIN — un CANDIDAT recevait donc systématiquement
     * une 403, d'où "Impossible de charger vos candidatures." même avec de
     * vraies candidatures en base. Cette méthode résout le Candidat courant
     * à partir de l'utilisateur authentifié et renvoie directement ses
     * candidatures, sans jamais exposer celles des autres candidats.
     * Renvoie une liste vide (jamais d'erreur) si aucun profil candidat
     * n'est encore rattaché à ce compte.
     */
    @Transactional(readOnly = true)
    public List<Candidature> getCandidaturesDuCandidatCourant(Authentication authentication) {
        Long utilisateurId = idUtilisateurConnecte(authentication);

        if (utilisateurId == null) {
            return List.of();
        }

        return candidatRepository.findByUtilisateurId(utilisateurId)
                .map(candidat -> candidatureRepository.findByCandidatId(candidat.getId()))
                .orElse(List.of());
    }

    /**
     * Fonctionnalité ajoutée (isolation multi-entreprise) : un recruteur ne
     * peut consulter les candidatures d'une offre que si cette offre
     * appartient à sa propre entreprise.
     */
    @Transactional(readOnly = true)
    public List<Candidature> getCandidaturesParOffre(Long offreId, Authentication authentication) {
        Offre offre = offreRepository.findById(offreId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Offre introuvable avec l'id : " + offreId
                ));

        accesEntrepriseService.verifierAppartenance(authentication, offre.getEntrepriseId());

        return candidatureRepository.findByOffreId(offreId);
    }

    @Transactional(readOnly = true)
    public List<Candidature> rechercherParStatut(String statut, Authentication authentication) {
        Long entrepriseId = accesEntrepriseService.entrepriseConnecte(authentication);

        if (entrepriseId == null) {
            return candidatureRepository.findByStatutContainingIgnoreCase(statut);
        }

        return candidatureRepository.findByOffre_EntrepriseIdAndStatutContainingIgnoreCase(entrepriseId, statut);
    }

    public void supprimerCandidature(Long id, Authentication authentication) {
        Candidature candidature = getCandidatureById(id);

        // Correctif : utilise estProprietaire (gère à la fois le candidat
        // propriétaire ET l'isolation multi-entreprise recruteur/manager/admin)
        // plutôt que verifierAppartenanceCandidature, qui ne gérait pas du
        // tout le cas d'un CANDIDAT retirant sa propre candidature — voir
        // "Mes candidatures" (bouton "Retirer").
        if (!estProprietaire(authentication, candidature)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Accès refusé à cette candidature."
            );
        }

        candidatureRepository.deleteById(id);
        securityAuditService.enregistrerAction(
                idUtilisateurConnecte(authentication),
                "CANDIDATURE_SUPPRIMEE",
                "CANDIDATURE",
                id,
                null
        );
    }

    /**
     * Fonctionnalité ajoutée (isolation multi-entreprise) : vérifie qu'une
     * candidature appartient à l'entreprise du recruteur/manager connecté
     * (via l'offre postulée) avant de la modifier ou de la supprimer.
     */
    private void verifierAppartenanceCandidature(Candidature candidature, Authentication authentication) {
        Long entrepriseId = candidature.getOffre() != null ? candidature.getOffre().getEntrepriseId() : null;
        accesEntrepriseService.verifierAppartenance(authentication, entrepriseId);
    }

    public boolean estRoleCandidat(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(autorite -> "ROLE_CANDIDAT".equals(autorite.getAuthority()));
    }

    /**
     * Un candidat ne peut accéder qu'à ses propres candidatures. Un recruteur
     * ou un manager ne peut accéder qu'aux candidatures reçues sur les
     * offres de sa propre entreprise (fonctionnalité ajoutée : isolation
     * multi-entreprise, voir {@link AccesEntrepriseService}) ; ADMIN garde
     * un accès complet.
     */
    public boolean estProprietaire(Authentication authentication, Candidature candidature) {
        if (estRoleCandidat(authentication)) {
            Long utilisateurId = Long.parseLong(authentication.getName());
            return candidature.getCandidat() != null
                    && candidature.getCandidat().getUtilisateurId() != null
                    && candidature.getCandidat().getUtilisateurId().equals(utilisateurId);
        }

        Long entrepriseId = candidature.getOffre() != null ? candidature.getOffre().getEntrepriseId() : null;
        return accesEntrepriseService.appartient(authentication, entrepriseId);
    }

    public boolean estCandidatCourant(Authentication authentication, Long candidatId) {
        if (!estRoleCandidat(authentication)) {
            return true;
        }

        Long utilisateurId = Long.parseLong(authentication.getName());
        return candidatRepository.findByUtilisateurId(utilisateurId)
                .map(Candidat::getId)
                .map(candidatId::equals)
                .orElse(false);
    }

    /** Seuil au-delà duquel un score IA déclenche une notification (Phase 2). */
    private static final int SEUIL_SCORE_IA_ELEVE = 80;

    /**
     * Calcule le score de compatibilité IA du candidat de cette candidature
     * par rapport à l'offre correspondante (réutilise le même algorithme que
     * la vue candidat, exposé ici pour le recruteur/manager).
     * <p>
     * PAS en lecture seule : un score élevé déclenche une notification
     * (Phase 2, voir {@link #notifierScoreEleve}), donc cette méthode peut
     * écrire en base même si elle est principalement consultative. Le
     * eventKey basé sur candidatureId garantit qu'un même score élevé n'est
     * notifié qu'une seule fois, même si ce calcul est relancé à chaque
     * ouverture du Dashboard / de l'Analyse IA.
     */
    public MatchResultDto calculerMatch(Long candidatureId) {
        Candidature candidature = getCandidatureById(candidatureId);
        Long utilisateurId = candidature.getCandidat() != null
                ? candidature.getCandidat().getUtilisateurId()
                : null;

        if (utilisateurId == null || candidature.getOffre() == null || candidature.getOffre().getId() == null) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "DONNEES_INSUFFISANTES",
                    "Impossible de calculer le score IA pour cette candidature."
            );
        }

        MatchResultDto resultat = offreService.calculerMatch(utilisateurId, candidature.getOffre().getId());
        notifierScoreEleve(candidature, resultat);

        return resultat;
    }

    /**
     * Variante silencieuse de {@link #calculerMatch(Long)} pour les vues qui
     * listent plusieurs candidatures (ex. file d'attente du manager) et ne
     * doivent pas être bloquées par une candidature dont le score ne peut pas
     * être calculé (offre supprimée, profil incomplet...). Tourne dans sa
     * propre transaction (REQUIRES_NEW) : sans cela, une exception ici —
     * même interceptée par l'appelant — marque la transaction (souvent en
     * lecture seule) de l'appelant comme rollback-only, et son commit final
     * échoue avec UnexpectedRollbackException malgré l'exception "gérée".
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public MatchResultDto calculerMatchSiPossible(Long candidatureId) {
        try {
            return calculerMatch(candidatureId);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    /**
     * PHASE 2 : prévient l'équipe de recrutement quand un candidat obtient
     * un score de compatibilité IA élevé (>= {@link #SEUIL_SCORE_IA_ELEVE}).
     */
    private void notifierScoreEleve(Candidature candidature, MatchResultDto resultat) {
        Offre offre = candidature.getOffre();

        if (offre == null || offre.getEntrepriseId() == null
                || resultat == null || resultat.getScore() < SEUIL_SCORE_IA_ELEVE) {
            return;
        }

        String nomCandidat = candidature.getCandidat() != null
                ? (candidature.getCandidat().getPrenom() + " " + candidature.getCandidat().getNom()).trim()
                : "Un candidat";

        notificationService.notifierEntreprise(
                offre.getEntrepriseId(),
                NotificationType.IA,
                NotificationPriority.IMPORTANT,
                "Profil à score IA élevé",
                nomCandidat + " obtient un score de compatibilité de " + resultat.getScore()
                        + "% pour l'offre \"" + offre.getTitre() + "\".",
                "/recruteur/analyse-ia",
                candidature.getCandidat() != null ? candidature.getCandidat().getId() : null,
                candidature.getId(),
                offre.getId(),
                null,
                true,
                "AI_SCORE_HIGH_" + candidature.getId()
        );
    }

    private void rattacherRelations(Candidature candidature) {
        if (candidature.getCandidat() != null &&
                candidature.getCandidat().getId() != null) {
            Long candidatId = candidature.getCandidat().getId();
            Candidat candidat = candidatRepository.findById(
                    candidatId
            ).orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Candidat introuvable avec l'id : " + candidatId
            ));
            candidature.setCandidat(candidat);
        }

        if (candidature.getOffre() != null &&
                candidature.getOffre().getId() != null) {
            Long offreId = candidature.getOffre().getId();
            Offre offre = offreRepository.findById(
                    offreId
            ).orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Offre introuvable avec l'id : " + offreId
            ));
            candidature.setOffre(offre);
        }
    }
}
