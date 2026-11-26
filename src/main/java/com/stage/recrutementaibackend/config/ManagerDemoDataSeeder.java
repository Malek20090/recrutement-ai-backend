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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Jeu de données de DEMONSTRATION pour l'espace manager (captures d'écran du
 * rapport / soutenance). Crée une entreprise "NovaTech Solutions", la
 * rattache aux comptes manager@ et recruteur@recrutement-ai.com (seulement
 * s'ils n'ont pas encore d'entreprise), publie 3 offres, et fait postuler 6
 * candidats : 4 en attente de décision manager (statut ENTRETIEN, avec
 * entretien et notes du recruteur) et 2 déjà tranchés par le manager
 * (ACCEPTEE / REFUSEE avec commentaire).
 * <p>
 * Passe par les vrais services (CandidatureService, EntretienService) pour
 * déclencher les notifications comme en usage réel. Idempotent : ne recrée
 * rien si les candidatures existent déjà. Désactivé avec
 * app.admin.seed-demo-accounts=false, comme AdminInitializer.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class ManagerDemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ManagerDemoDataSeeder.class);

    private static final String NOM_ENTREPRISE = "NovaTech Solutions";
    private static final String MOT_DE_PASSE_TEST = "Test1234!";

    private final UtilisateurRepository utilisateurRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final CandidatRepository candidatRepository;
    private final OffreRepository offreRepository;
    private final CandidatureRepository candidatureRepository;
    private final CandidatureService candidatureService;
    private final EntretienService entretienService;
    private final PasswordEncoder passwordEncoder;
    private final boolean actif;

    public ManagerDemoDataSeeder(
            UtilisateurRepository utilisateurRepository,
            EntrepriseRepository entrepriseRepository,
            CandidatRepository candidatRepository,
            OffreRepository offreRepository,
            CandidatureRepository candidatureRepository,
            CandidatureService candidatureService,
            EntretienService entretienService,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.seed-demo-accounts:true}") boolean actif
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.candidatRepository = candidatRepository;
        this.offreRepository = offreRepository;
        this.candidatureRepository = candidatureRepository;
        this.candidatureService = candidatureService;
        this.entretienService = entretienService;
        this.passwordEncoder = passwordEncoder;
        this.actif = actif;
    }

    @Override
    public void run(String... args) {
        if (!actif) {
            return;
        }
        try {
            seed();
        } catch (Exception e) {
            // Non bloquant : ne doit jamais empêcher le backend de démarrer.
            log.warn("ManagerDemoDataSeeder : échec du seed de démonstration ({})", e.getMessage());
        }
    }

    private void seed() {
        Utilisateur manager = utilisateurRepository.findByEmail("manager@recrutement-ai.com").orElse(null);
        Utilisateur recruteur = utilisateurRepository.findByEmail("recruteur@recrutement-ai.com").orElse(null);
        if (manager == null || recruteur == null) {
            log.info("ManagerDemoDataSeeder : comptes manager/recruteur de démo introuvables, seed ignoré.");
            return;
        }

        Entreprise entreprise = entreprise();
        rattacher(manager, entreprise);
        rattacher(recruteur, entreprise);

        Offre fullStack = offre(entreprise,
                "Développeur Full Stack Angular / Spring Boot", "Tunis", 2200.0, 3000.0,
                "Conception et développement de nouvelles fonctionnalités web (frontend Angular, API REST Spring Boot) "
                        + "au sein d'une équipe agile de 6 personnes.",
                "[\"Angular\",\"TypeScript\",\"Spring Boot\",\"MySQL\"]");
        Offre devops = offre(entreprise,
                "Ingénieur DevOps", "Tunis", 2500.0, 3500.0,
                "Mise en place et maintenance des pipelines CI/CD, conteneurisation des applications et supervision "
                        + "des environnements de production.",
                "[\"Docker\",\"Jenkins\",\"Kubernetes\",\"Linux\"]");
        Offre data = offre(entreprise,
                "Data Scientist Junior", "Sfax", 1800.0, 2600.0,
                "Analyse des données de recrutement, construction de modèles de scoring et de tableaux de bord "
                        + "pour les équipes métier.",
                "[\"Python\",\"Pandas\",\"Machine Learning\",\"SQL\"]");

        Long recruteurId = recruteur.getId();

        // 4 dossiers en attente de décision manager (statut ENTRETIEN).
        enEntretien(candidat("Khelifi", "Amira", "amira.khelifi.demo@example.com", "+216 22 418 903"),
                fullStack, recruteurId, 12, -2, "TERMINE",
                "Très bonne maîtrise d'Angular et de Spring Boot, a présenté un projet de stage complet. "
                        + "Communication claire. Avis recruteur : favorable.");
        enEntretien(candidat("Hammami", "Youssef", "youssef.hammami.demo@example.com", "+216 98 205 117"),
                devops, recruteurId, 10, -1, "TERMINE",
                "Expérience solide sur Docker et Jenkins, connaissances Kubernetes à approfondir. "
                        + "Avis recruteur : favorable avec réserve.");
        enEntretien(candidat("Jlassi", "Mehdi", "mehdi.jlassi.demo@example.com", "+216 55 731 640"),
                fullStack, recruteurId, 8, -1, "TERMINE",
                "Bon niveau technique en backend, frontend Angular plus léger. Disponible immédiatement.");
        enEntretien(candidat("Mansouri", "Ines", "ines.mansouri.demo@example.com", "+216 27 964 382"),
                data, recruteurId, 6, 2, "A_VENIR",
                "Profil prometteur (projet de fin d'études en NLP). Entretien technique prévu avec l'équipe data.");

        // 2 dossiers déjà tranchés par le manager (historique des décisions).
        decide(candidat("Bouazizi", "Rania", "rania.bouazizi.demo@example.com", "+216 50 312 774"),
                devops, recruteurId, 20, "ACCEPTEE",
                "Excellent entretien technique et très bonne adéquation avec l'équipe. Proposition d'embauche validée.");
        decide(candidat("Ferchichi", "Omar", "omar.ferchichi.demo@example.com", "+216 93 640 258"),
                data, recruteurId, 18, "REFUSEE",
                "Bases en machine learning encore insuffisantes pour le poste ; candidature à reconsidérer dans 6 mois.");

        log.info("ManagerDemoDataSeeder : données de démonstration manager prêtes ({}).", NOM_ENTREPRISE);
    }

    private void enEntretien(Candidat candidat, Offre offre, Long recruteurId,
                             int joursDepuisCandidature, int decalageEntretien,
                             String statutEntretien, String notes) {
        Candidature candidature = postuler(candidat, offre, joursDepuisCandidature);
        if (candidature == null) {
            return;
        }
        candidatureService.modifierStatut(candidature.getId(), "ENTRETIEN", null);

        EntretienUpsertRequest requete = new EntretienUpsertRequest();
        requete.setCandidatureId(candidature.getId());
        requete.setRecruteurId(recruteurId);
        requete.setDateEntretien(LocalDate.now().plusDays(decalageEntretien).toString());
        requete.setHeureDebut("10:00");
        requete.setHeureFin("11:00");
        requete.setType("VISIOCONFERENCE");
        requete.setLieuOuOutil("Google Meet");
        requete.setStatut(statutEntretien);
        requete.setNotes(notes);
        entretienService.creer(requete, recruteurId);
    }

    private void decide(Candidat candidat, Offre offre, Long recruteurId,
                        int joursDepuisCandidature, String decision, String commentaire) {
        Candidature candidature = postuler(candidat, offre, joursDepuisCandidature);
        if (candidature == null) {
            return;
        }
        candidatureService.modifierStatut(candidature.getId(), "ENTRETIEN", null);

        EntretienUpsertRequest requete = new EntretienUpsertRequest();
        requete.setCandidatureId(candidature.getId());
        requete.setRecruteurId(recruteurId);
        requete.setDateEntretien(LocalDate.now().minusDays(joursDepuisCandidature - 5L).toString());
        requete.setHeureDebut("14:00");
        requete.setHeureFin("15:00");
        requete.setType("PRESENTIEL");
        requete.setLieuOuOutil("Locaux NovaTech, Tunis");
        requete.setStatut("TERMINE");
        entretienService.creer(requete, recruteurId);

        candidatureService.enregistrerDecisionManager(candidature.getId(), decision, commentaire, null);
    }

    /** Crée la candidature, ou renvoie null si elle existe déjà (idempotence). */
    private Candidature postuler(Candidat candidat, Offre offre, int joursDepuisCandidature) {
        boolean existe = candidatureRepository.findByCandidatId(candidat.getId()).stream()
                .anyMatch(c -> c.getOffre() != null && offre.getId().equals(c.getOffre().getId()));
        if (existe) {
            return null;
        }
        Candidature candidature = new Candidature();
        candidature.setCandidat(candidat);
        candidature.setOffre(offre);
        candidature.setDateCandidature(LocalDate.now().minusDays(joursDepuisCandidature).toString());
        return candidatureService.ajouterCandidature(candidature, null);
    }

    private Entreprise entreprise() {
        return entrepriseRepository.findByNomIgnoreCase(NOM_ENTREPRISE).orElseGet(() -> {
            Entreprise entreprise = new Entreprise();
            entreprise.setNom(NOM_ENTREPRISE);
            entreprise.setSecteur("Développement logiciel");
            entreprise.setLocalisation("Tunis");
            entreprise.setTaille("51-200");
            entreprise.setAnneeCreation(2016);
            entreprise.setDescription("Éditeur de solutions web et data pour les entreprises tunisiennes et européennes.");
            entreprise.setActive(true);
            entreprise.setVerified(true);
            return entrepriseRepository.save(entreprise);
        });
    }

    private void rattacher(Utilisateur utilisateur, Entreprise entreprise) {
        if (utilisateur.getEntrepriseId() == null) {
            utilisateur.setEntrepriseId(entreprise.getId());
            utilisateurRepository.save(utilisateur);
        }
    }

    private Offre offre(Entreprise entreprise, String titre, String ville, Double salaireMin, Double salaireMax,
                        String description, String competencesJson) {
        for (Offre existante : offreRepository.findByTitreContainingIgnoreCase(titre)) {
            if (entreprise.getId().equals(existante.getEntrepriseId())) {
                return existante;
            }
        }
        Offre offre = new Offre();
        offre.setTitre(titre);
        offre.setDescription(description);
        offre.setEntreprise(entreprise.getNom());
        offre.setEntrepriseId(entreprise.getId());
        offre.setVille(ville);
        offre.setTypeContrat("CDI");
        offre.setSalaireMin(salaireMin);
        offre.setSalaireMax(salaireMax);
        offre.setCompetencesObligatoiresJson(competencesJson);
        offre.setStatut("ACTIVE");
        offre.setDatePublication(LocalDate.now().minusDays(25).toString());
        return offreRepository.save(offre);
    }

    private Candidat candidat(String nom, String prenom, String email, String telephone) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            Utilisateur nouveau = new Utilisateur();
            nouveau.setNom(nom);
            nouveau.setPrenom(prenom);
            nouveau.setEmail(email);
            nouveau.setTelephone(telephone);
            nouveau.setMotDePasse(passwordEncoder.encode(MOT_DE_PASSE_TEST));
            nouveau.setRole(Role.CANDIDAT);
            nouveau.setActif(true);
            return utilisateurRepository.save(nouveau);
        });

        return candidatRepository.findByUtilisateurId(utilisateur.getId()).orElseGet(() -> {
            Candidat candidat = new Candidat();
            candidat.setNom(nom);
            candidat.setPrenom(prenom);
            candidat.setEmail(email);
            candidat.setTelephone(telephone);
            candidat.setUtilisateur(utilisateur);
            return candidatRepository.save(candidat);
        });
    }
}
