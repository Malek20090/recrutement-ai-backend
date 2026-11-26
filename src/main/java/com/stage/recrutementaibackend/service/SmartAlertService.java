package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.AdminInsightsDtos.SmartAlertDto;
import com.stage.recrutementaibackend.dto.AdminInsightsDtos.SmartAlertsResponse;
import com.stage.recrutementaibackend.entity.Candidature;
import com.stage.recrutementaibackend.entity.Entreprise;
import com.stage.recrutementaibackend.entity.Entretien;
import com.stage.recrutementaibackend.entity.Role;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.repository.CandidatureRepository;
import com.stage.recrutementaibackend.repository.EntrepriseRepository;
import com.stage.recrutementaibackend.repository.EntretienRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Alertes intelligentes de la page Admin > Recruteurs.
 *
 * Contrainte explicite du produit : les alertes doivent être calculées par
 * des règles métier déterministes côté backend, jamais inventées par une IA.
 * Cette classe ne fait donc appel à aucun modèle : chaque alerte découle
 * directement des données réelles (Utilisateur, Entretien, Candidature).
 *
 * Le modèle de données actuel ne permet pas d'attribuer une candidature à un
 * recruteur précis (seule l'entreprise propriétaire de l'offre est connue) ;
 * les règles qui, dans la demande initiale, parlaient de "traitement de
 * candidature par un recruteur" sont donc honnêtement recalées sur le seul
 * signal réellement attribuable à un recruteur : ses entretiens
 * (Entretien.recruteurId).
 */
@Service
public class SmartAlertService {

    private static final DateTimeFormatter DATE_ENTRETIEN = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final UtilisateurRepository utilisateurRepository;
    private final EntretienRepository entretienRepository;
    private final CandidatureRepository candidatureRepository;
    private final EntrepriseRepository entrepriseRepository;

    private final long inactiviteJours;
    private final long inactiviteCritiqueJours;
    private final long suspensionJours;
    private final long jamaisActifJours;
    private final long candidaturesAttenteSeuil;
    private final long candidaturesAttenteSeuilCritique;
    private final long entretienSansDecisionJours;

    public SmartAlertService(
            UtilisateurRepository utilisateurRepository,
            EntretienRepository entretienRepository,
            CandidatureRepository candidatureRepository,
            EntrepriseRepository entrepriseRepository,
            @Value("${app.admin.alerts.inactivite-jours}") long inactiviteJours,
            @Value("${app.admin.alerts.inactivite-critique-jours}") long inactiviteCritiqueJours,
            @Value("${app.admin.alerts.suspension-jours}") long suspensionJours,
            @Value("${app.admin.alerts.jamais-actif-jours}") long jamaisActifJours,
            @Value("${app.admin.alerts.candidatures-attente-seuil}") long candidaturesAttenteSeuil,
            @Value("${app.admin.alerts.candidatures-attente-seuil-critique}") long candidaturesAttenteSeuilCritique,
            @Value("${app.admin.alerts.entretien-sans-decision-jours}") long entretienSansDecisionJours
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.entretienRepository = entretienRepository;
        this.candidatureRepository = candidatureRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.inactiviteJours = inactiviteJours;
        this.inactiviteCritiqueJours = inactiviteCritiqueJours;
        this.suspensionJours = suspensionJours;
        this.jamaisActifJours = jamaisActifJours;
        this.candidaturesAttenteSeuil = candidaturesAttenteSeuil;
        this.candidaturesAttenteSeuilCritique = candidaturesAttenteSeuilCritique;
        this.entretienSansDecisionJours = entretienSansDecisionJours;
    }

    public SmartAlertsResponse genererAlertes() {
        LocalDateTime maintenant = LocalDateTime.now();

        List<Utilisateur> recruteurs = utilisateurRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.RECRUTEUR)
                .toList();

        Map<Long, List<Entretien>> entretiensParRecruteur = entretienRepository.findAll().stream()
                .filter(e -> e.getRecruteurId() != null)
                .collect(Collectors.groupingBy(Entretien::getRecruteurId));

        Map<Long, Entreprise> entreprisesParId = new HashMap<>();

        List<SmartAlertDto> alertes = new ArrayList<>();

        for (Utilisateur recruteur : recruteurs) {
            List<Entretien> siens = entretiensParRecruteur.getOrDefault(recruteur.getId(), List.of());
            Entreprise entreprise = resoudreEntreprise(recruteur.getEntrepriseId(), entreprisesParId);

            ajouterAlerteSuspension(alertes, recruteur, entreprise, maintenant);
            ajouterAlerteSansEntreprise(alertes, recruteur);
            ajouterAlerteInactivite(alertes, recruteur, entreprise, siens, maintenant);
            ajouterAlerteEntretiensSansDecision(alertes, recruteur, entreprise, siens);
        }

        ajouterAlertesCandidaturesEnAttente(alertes, recruteurs, entreprisesParId);

        alertes.sort(
                Comparator.comparing((SmartAlertDto a) -> niveauPoids(a.getNiveau())).reversed()
                        .thenComparing(SmartAlertDto::getDate, Comparator.nullsLast(Comparator.reverseOrder()))
        );

        return new SmartAlertsResponse(alertes, maintenant.toString());
    }

    private void ajouterAlerteSuspension(
            List<SmartAlertDto> alertes, Utilisateur recruteur, Entreprise entreprise, LocalDateTime maintenant
    ) {
        if (recruteur.isActif() || recruteur.getDateModification() == null) {
            return;
        }
        long jours = Duration.between(recruteur.getDateModification(), maintenant).toDays();
        if (jours < suspensionJours) {
            return;
        }
        String niveau = jours >= suspensionJours * 3 ? "CRITIQUE" : "IMPORTANT";
        alertes.add(construireAlerte(
                "COMPTE_SUSPENDU",
                niveau,
                "bouclier-alerte",
                "Compte suspendu depuis " + jours + " jour" + (jours > 1 ? "s" : ""),
                "Ce compte recruteur est suspendu depuis " + jours + " jour" + (jours > 1 ? "s" : "")
                        + " (dernière modification le " + recruteur.getDateModification() + ").",
                recruteur, entreprise, recruteur.getDateModification(),
                Map.of("joursSuspendu", jours)
        ));
    }

    private void ajouterAlerteSansEntreprise(List<SmartAlertDto> alertes, Utilisateur recruteur) {
        if (recruteur.getEntrepriseId() != null || !recruteur.isActif()) {
            return;
        }
        alertes.add(construireAlerte(
                "SANS_ENTREPRISE",
                "INFO",
                "utilisateur-interrogation",
                "Recruteur sans entreprise affectée",
                "Ce recruteur n'est rattaché à aucune entreprise et ne peut donc pas être productif.",
                recruteur, null, recruteur.getDateCreation(),
                null
        ));
    }

    private void ajouterAlerteInactivite(
            List<SmartAlertDto> alertes,
            Utilisateur recruteur,
            Entreprise entreprise,
            List<Entretien> siens,
            LocalDateTime maintenant
    ) {
        if (!recruteur.isActif()) {
            return;
        }

        if (siens.isEmpty()) {
            if (recruteur.getDateCreation() == null) {
                return;
            }
            long joursDepuisCreation = Duration.between(recruteur.getDateCreation(), maintenant).toDays();
            if (joursDepuisCreation >= jamaisActifJours) {
                alertes.add(construireAlerte(
                        "JAMAIS_ACTIF",
                        joursDepuisCreation >= jamaisActifJours * 2 ? "IMPORTANT" : "ATTENTION",
                        "horloge-attente",
                        "Aucun entretien organisé depuis la création du compte",
                        "Ce recruteur a été créé il y a " + joursDepuisCreation + " jours et n'a organisé aucun entretien.",
                        recruteur, entreprise, recruteur.getDateCreation(),
                        Map.of("joursDepuisCreation", joursDepuisCreation)
                ));
            }
            return;
        }

        LocalDateTime dernierEntretien = siens.stream()
                .map(Entretien::getCreatedAt)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);

        if (dernierEntretien == null) {
            return;
        }

        long joursInactif = Duration.between(dernierEntretien, maintenant).toDays();
        if (joursInactif >= inactiviteCritiqueJours) {
            alertes.add(construireAlerte(
                    "INACTIVITE",
                    "CRITIQUE",
                    "horloge-attente",
                    "Recruteur inactif depuis " + joursInactif + " jours",
                    "Aucun entretien organisé par ce recruteur depuis " + joursInactif + " jours.",
                    recruteur, entreprise, dernierEntretien,
                    Map.of("joursInactif", joursInactif, "dernierEntretien", dernierEntretien.toString())
            ));
        } else if (joursInactif >= inactiviteJours) {
            alertes.add(construireAlerte(
                    "INACTIVITE",
                    "ATTENTION",
                    "horloge-attente",
                    "Recruteur inactif depuis " + joursInactif + " jours",
                    "Aucun entretien organisé par ce recruteur depuis " + joursInactif + " jours.",
                    recruteur, entreprise, dernierEntretien,
                    Map.of("joursInactif", joursInactif, "dernierEntretien", dernierEntretien.toString())
            ));
        }
    }

    private void ajouterAlerteEntretiensSansDecision(
            List<SmartAlertDto> alertes, Utilisateur recruteur, Entreprise entreprise, List<Entretien> siens
    ) {
        LocalDate aujourdHui = LocalDate.now();

        long enRetard = siens.stream()
                .filter(e -> "A_VENIR".equalsIgnoreCase(e.getStatut()))
                .filter(e -> {
                    LocalDate date = parseDateEntretien(e.getDateEntretien());
                    return date != null && date.isBefore(aujourdHui.minusDays(entretienSansDecisionJours));
                })
                .count();

        if (enRetard == 0) {
            return;
        }

        String niveau = enRetard >= 3 ? "IMPORTANT" : "ATTENTION";
        alertes.add(construireAlerte(
                "ENTRETIENS_SANS_DECISION",
                niveau,
                "calendrier-alerte",
                enRetard + " entretien" + (enRetard > 1 ? "s" : "") + " passé" + (enRetard > 1 ? "s" : "") + " sans décision enregistrée",
                "Ce recruteur a " + enRetard + " entretien" + (enRetard > 1 ? "s" : "")
                        + " dont la date est dépassée sans que le statut ait été mis à jour (toujours \"À venir\").",
                recruteur, entreprise, null,
                Map.of("nombreEntretiensEnRetard", enRetard)
        ));
    }

    private void ajouterAlertesCandidaturesEnAttente(
            List<SmartAlertDto> alertes, List<Utilisateur> recruteurs, Map<Long, Entreprise> entreprisesParId
    ) {
        List<Candidature> candidatures = candidatureRepository.findAll();

        Map<Long, Long> enAttenteParEntreprise = candidatures.stream()
                .filter(c -> c.getOffre() != null && c.getOffre().getEntrepriseId() != null)
                .filter(c -> estEnAttente(c.getStatut()))
                .collect(Collectors.groupingBy(c -> c.getOffre().getEntrepriseId(), Collectors.counting()));

        for (Map.Entry<Long, Long> entry : enAttenteParEntreprise.entrySet()) {
            Long entrepriseId = entry.getKey();
            long total = entry.getValue();
            if (total < candidaturesAttenteSeuil) {
                continue;
            }

            String niveau = total >= candidaturesAttenteSeuilCritique ? "CRITIQUE" : "IMPORTANT";
            Entreprise entreprise = resoudreEntreprise(entrepriseId, entreprisesParId);
            String nomEntreprise = entreprise != null ? entreprise.getNom() : "cette entreprise";

            List<Utilisateur> equipe = recruteurs.stream()
                    .filter(r -> entrepriseId.equals(r.getEntrepriseId()) && r.isActif())
                    .toList();

            String titre = total + " candidatures en attente chez " + nomEntreprise;
            String explication = "Cette entreprise compte " + total
                    + " candidatures en attente de traitement. Cette alerte est calculée au niveau de l'entreprise : "
                    + "le modèle de données actuel n'attribue pas une candidature à un recruteur précis.";

            if (equipe.isEmpty()) {
                SmartAlertDto alerte = new SmartAlertDto();
                alerte.setId("CANDIDATURES_ATTENTE_ENTREPRISE_" + entrepriseId);
                alerte.setType("CANDIDATURES_EN_ATTENTE");
                alerte.setNiveau(niveau);
                alerte.setIcone("dossier-alerte");
                alerte.setTitre(titre);
                alerte.setExplication(explication + " Aucun recruteur actif n'est actuellement affecté à cette entreprise.");
                alerte.setEntrepriseId(entrepriseId);
                alerte.setEntrepriseNom(nomEntreprise);
                alerte.setDate(LocalDateTime.now().toString());
                alerte.setDonnees(Map.of("candidaturesEnAttente", total));
                alertes.add(alerte);
                continue;
            }

            for (Utilisateur recruteur : equipe) {
                alertes.add(construireAlerte(
                        "CANDIDATURES_EN_ATTENTE",
                        niveau,
                        "dossier-alerte",
                        titre,
                        explication,
                        recruteur, entreprise, LocalDateTime.now(),
                        Map.of("candidaturesEnAttente", total)
                ));
            }
        }
    }

    private boolean estEnAttente(String statut) {
        if (statut == null || statut.isBlank()) {
            return true;
        }
        String normalise = statut.trim().toUpperCase();
        return !normalise.equals("ACCEPTEE") && !normalise.equals("REFUSEE");
    }

    private LocalDate parseDateEntretien(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valeur, DATE_ENTRETIEN);
        } catch (Exception exception) {
            return null;
        }
    }

    private Entreprise resoudreEntreprise(Long entrepriseId, Map<Long, Entreprise> cache) {
        if (entrepriseId == null) {
            return null;
        }
        return cache.computeIfAbsent(entrepriseId, id -> entrepriseRepository.findById(id).orElse(null));
    }

    private SmartAlertDto construireAlerte(
            String type,
            String niveau,
            String icone,
            String titre,
            String explication,
            Utilisateur recruteur,
            Entreprise entreprise,
            LocalDateTime date,
            Map<String, Object> donnees
    ) {
        SmartAlertDto dto = new SmartAlertDto();
        dto.setId(type + "_" + recruteur.getId());
        dto.setType(type);
        dto.setNiveau(niveau);
        dto.setIcone(icone);
        dto.setTitre(titre);
        dto.setExplication(explication);
        dto.setRecruteurId(recruteur.getId());
        dto.setRecruteurNom((nullToBlank(recruteur.getPrenom()) + " " + nullToBlank(recruteur.getNom())).trim());
        if (entreprise != null) {
            dto.setEntrepriseId(entreprise.getId());
            dto.setEntrepriseNom(entreprise.getNom());
        }
        dto.setDate((date != null ? date : LocalDateTime.now()).toString());
        dto.setDonnees(donnees);
        return dto;
    }

    private String nullToBlank(String valeur) {
        return valeur == null ? "" : valeur;
    }

    private int niveauPoids(String niveau) {
        return switch (niveau == null ? "" : niveau) {
            case "CRITIQUE" -> 3;
            case "IMPORTANT" -> 2;
            case "ATTENTION" -> 1;
            default -> 0;
        };
    }
}
