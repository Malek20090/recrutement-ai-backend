package com.stage.recrutementaibackend.config;

import com.stage.recrutementaibackend.dto.EntretienDtos.EntretienUpsertRequest;
import com.stage.recrutementaibackend.entity.Candidat;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.entity.Entreprise;
import com.stage.recrutementaibackend.entity.Offre;
import com.stage.recrutementaibackend.entity.Role;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.repository.CandidatRepository;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.EntrepriseRepository;
import com.stage.recrutementaibackend.repository.OffreRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import com.stage.recrutementaibackend.service.CandidatureService;
import com.stage.recrutementaibackend.service.EntretienService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * COMPOSANT DE TEST TEMPORAIRE — à supprimer une fois l'appli validée de
 * bout en bout (candidats, offres, candidatures, entretiens, notifications).
 * <p>
 * Peuple, au démarrage du backend, un jeu de données réaliste ET
 * déclenche RÉELLEMENT la génération automatique de notifications, en
 * passant systématiquement par les mêmes méthodes de service que
 * l'application (CandidatureService, EntretienService) plutôt qu'en
 * insérant directement en base — une notification ne peut jamais être
 * créée par un simple INSERT SQL, seul le code Java la déclenche (voir
 * NotificationService.creerSiAbsent). Les mots de passe des comptes créés
 * sont encodés avec le même {@link PasswordEncoder} que le reste de
 * l'appli (voir AdminInitializer), donc les connexions fonctionnent
 * normalement.
 * <p>
 * Idempotent : relance sans effet si les données de test existent déjà
 * (vérifie avant chaque création), donc peut rester en place sans
 * dupliquer quoi que ce soit à chaque redémarrage. {@code @Order(LOWEST_PRECEDENCE)}
 * garantit qu'il s'exécute après {@link AdminInitializer} (qui crée le
 * compte candidat@recrutement-ai.com réutilisé ici), quel que soit
 * l'ordre d'enregistrement des beans.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class NotificationTestDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(NotificationTestDataSeeder.class);

    private static final String EMAIL_RECRUTEUR = "amine@gmail.com";
    private static final String MOT_DE_PASSE_TEST = "Test1234!";

    private final UtilisateurRepository utilisateurRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final CandidatRepository candidatRepository;
    private final OffreRepository offreRepository;
    private final CandidatureRepository candidatureRepository;
    private final CandidatureService candidatureService;
    private final EntretienService entretienService;
    private final PasswordEncoder passwordEncoder;

    public NotificationTestDataSeeder(
            UtilisateurRepository utilisateurRepository,
            EntrepriseRepository entrepriseRepository,
            CandidatRepository candidatRepository,
            OffreRepository offreRepository,
            CandidatureRepository candidatureRepository,
            CandidatureService candidatureService,
            EntretienService entretienService,
            PasswordEncoder passwordEncoder
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.candidatRepository = candidatRepository;
        this.offreRepository = offreRepository;
        this.candidatureRepository = candidatureRepository;
        this.candidatureService = candidatureService;
        this.entretienService = entretienService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        try {
            seed();
        } catch (Exception e) {
            // Non bloquant : un échec ici ne doit jamais empêcher le
            // backend de démarrer normalement.
            log.warn("NotificationTestDataSeeder : échec du seed de test ({})", e.getMessage());
        }
    }

    private void seed() {
        Utilisateur recruteur = utilisateurRepository.findByEmail(EMAIL_RECRUTEUR).orElse(null);
        if (recruteur == null) {
            log.info("NotificationTestDataSeeder : compte {} introuvable, seed ignoré.", EMAIL_RECRUTEUR);
            return;
        }

        Entreprise entreprise = rattacherEntreprise(recruteur);

        // Compte candidat déjà créé par AdminInitializer au démarrage —
        // on lui donne juste la fiche "candidats" qui lui manque.
        Utilisateur utilisateurCandidatSeed = utilisateurRepository.findByEmail("candidat@recrutement-ai.com").orElse(null);
        Candidat candidatSeed = utilisateurCandidatSeed != null
                ? candidatRepository.findByUtilisateurId(utilisateurCandidatSeed.getId())
                        .orElseGet(() -> creerCandidat(utilisateurCandidatSeed))
                : null;

        // Trois candidats de test supplémentaires, avec compte de connexion
        // (mot de passe : Test1234!) encodé via le PasswordEncoder réel de
        // l'appli — ils fonctionnent donc pour se connecter normalement.
        Candidat candidat1 = candidatDeTest("Ben Ali", "Sara", "sara.benali.test@example.com");
        Candidat candidat2 = candidatDeTest("Trabelsi", "Karim", "karim.trabelsi.test@example.com");
        Candidat candidat3 = candidatDeTest("Gharbi", "Yasmine", "yasmine.gharbi.test@example.com");

        Offre offreTestNotif = offreDeTest("Offre Test Notifications", "Tunis", "CDI", entreprise);
        Offre offreFullStack = offreDeTest("Développeur Full Stack", "Tunis", "CDI", entreprise);
        Offre offreDataAnalyst = offreDeTest("Data Analyst", "Sfax", "CDI", entreprise);

        // Scénario 1 (déjà présent avant l'extension) : candidature +
        // changement de statut + entretien planifié, pour le compte de
        // test candidat@recrutement-ai.com.
        if (candidatSeed != null) {
            postulerSiAbsent(candidatSeed, offreTestNotif, recruteur, "ENTRETIEN", true);
        }

        // Scénario 2 : candidature simple, laissée "NOUVELLE" (pas de
        // changement de statut) — pour voir un dossier "à traiter".
        postulerSiAbsent(candidat1, offreFullStack, recruteur, null, false);

        // Scénario 3 : candidature présélectionnée.
        postulerSiAbsent(candidat2, offreDataAnalyst, recruteur, "PRESELECTIONNEE", false);

        // Scénario 4 : candidature refusée.
        postulerSiAbsent(candidat3, offreFullStack, recruteur, "REFUSEE", false);

        log.info("NotificationTestDataSeeder : jeu de données de démo prêt (3 offres, 4 candidats de test, candidatures variées).");
    }

    /**
     * Fait postuler {@code candidat} à {@code offre} (via le vrai
     * CandidatureService — déclenche "Nouvelle candidature reçue" pour
     * les recruteurs/managers de l'entreprise), puis, si {@code statut}
     * est renseigné, applique ce changement de statut (déclenche "Mise à
     * jour de votre candidature" pour le candidat). Si
     * {@code planifierEntretien} est vrai, planifie en plus un entretien
     * (déclenche "Entretien planifié" pour le candidat). Ne fait rien si
     * une candidature de ce candidat pour cette offre existe déjà
     * (idempotence).
     */
    private void postulerSiAbsent(
            Candidat candidat,
            Offre offre,
            Utilisateur recruteur,
            String statut,
            boolean planifierEntretien
    ) {
        if (candidat == null || offre == null) {
            return;
        }

        boolean existe = candidatureRepository.findByCandidatId(candidat.getId()).stream()
                .anyMatch(c -> c.getOffre() != null && offre.getId().equals(c.getOffre().getId()));

        if (existe) {
            return;
        }

        Candidature candidature = new Candidature();
        candidature.setCandidat(candidat);
        candidature.setOffre(offre);

        Candidature enregistree = candidatureService.ajouterCandidature(candidature, null);
        log.info("NotificationTestDataSeeder : candidature de test #{} créée ({} -> {}).",
                enregistree.getId(), candidat.getEmail(), offre.getTitre());

        if (statut != null) {
            candidatureService.modifierStatut(enregistree.getId(), statut, null);
        }

        if (planifierEntretien) {
            EntretienUpsertRequest requeteEntretien = new EntretienUpsertRequest();
            requeteEntretien.setCandidatureId(enregistree.getId());
            requeteEntretien.setRecruteurId(recruteur.getId());
            requeteEntretien.setDateEntretien(LocalDate.now().plusDays(3).toString());
            requeteEntretien.setHeureDebut("10:00");
            requeteEntretien.setType("VISIO");
            entretienService.creer(requeteEntretien, recruteur.getId());
        }
    }

    private Entreprise rattacherEntreprise(Utilisateur recruteur) {
        if (recruteur.getEntrepriseId() != null) {
            return entrepriseRepository.findById(recruteur.getEntrepriseId()).orElse(null);
        }

        Entreprise entreprise = new Entreprise();
        entreprise.setNom("Entreprise Test Notifications");
        entreprise.setSecteur("Tech");
        entreprise.setLocalisation("Tunis");
        entreprise.setDescription("Entreprise créée automatiquement pour peupler les données de test.");
        entreprise.setTaille("11-50");
        Entreprise enregistree = entrepriseRepository.save(entreprise);

        recruteur.setEntrepriseId(enregistree.getId());
        utilisateurRepository.save(recruteur);

        log.info("NotificationTestDataSeeder : entreprise de test #{} créée et rattachée à {}.",
                enregistree.getId(), EMAIL_RECRUTEUR);

        return enregistree;
    }

    private Candidat creerCandidat(Utilisateur utilisateurCandidat) {
        Candidat candidat = new Candidat();
        candidat.setNom(utilisateurCandidat.getNom());
        candidat.setPrenom(utilisateurCandidat.getPrenom());
        candidat.setEmail(utilisateurCandidat.getEmail());
        candidat.setUtilisateur(utilisateurCandidat);
        return candidatRepository.save(candidat);
    }

    /**
     * Crée (ou réutilise si déjà présent) un compte candidat complet :
     * Utilisateur (mot de passe encodé via le vrai PasswordEncoder de
     * l'appli, donc utilisable pour se connecter) + fiche Candidat liée.
     */
    private Candidat candidatDeTest(String nom, String prenom, String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            Utilisateur nouveau = new Utilisateur();
            nouveau.setNom(nom);
            nouveau.setPrenom(prenom);
            nouveau.setEmail(email.toLowerCase());
            nouveau.setMotDePasse(passwordEncoder.encode(MOT_DE_PASSE_TEST));
            nouveau.setRole(Role.CANDIDAT);
            nouveau.setActif(true);
            Utilisateur enregistre = utilisateurRepository.save(nouveau);
            log.info("NotificationTestDataSeeder : compte candidat de test {} créé (mot de passe : {}).",
                    email, MOT_DE_PASSE_TEST);
            return enregistre;
        });

        return candidatRepository.findByUtilisateurId(utilisateur.getId())
                .orElseGet(() -> creerCandidat(utilisateur));
    }

    /** Crée (ou réutilise si déjà présent) une offre de test rattachée à l'entreprise. */
    private Offre offreDeTest(String titre, String ville, String typeContrat, Entreprise entreprise) {
        List<Offre> existantes = offreRepository.findByTitreContainingIgnoreCase(titre);
        for (Offre existante : existantes) {
            if (entreprise == null || entreprise.getId().equals(existante.getEntrepriseId())) {
                return existante;
            }
        }

        Offre offre = new Offre();
        offre.setTitre(titre);
        offre.setDescription("Offre créée automatiquement pour peupler les données de test.");
        offre.setEntreprise(entreprise != null ? entreprise.getNom() : "Entreprise Test");
        offre.setVille(ville);
        offre.setEntrepriseId(entreprise != null ? entreprise.getId() : null);
        offre.setTypeContrat(typeContrat);
        offre.setStatut("ACTIVE");
        offre.setDatePublication(LocalDate.now().toString());
        Offre enregistree = offreRepository.save(offre);

        log.info("NotificationTestDataSeeder : offre de test #{} créée ({}).", enregistree.getId(), titre);

        return enregistree;
    }
}
