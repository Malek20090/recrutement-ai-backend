package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.dto.NotificationDtos.NotificationCreateRequest;
import com.stage.recrutementaibackend.dto.NotificationDtos.NotificationPreferenceRequest;
import com.stage.recrutementaibackend.dto.NotificationDtos.NotificationPreferenceResponse;
import com.stage.recrutementaibackend.dto.NotificationDtos.NotificationResponse;
import com.stage.recrutementaibackend.dto.NotificationDtos.PageDto;
import com.stage.recrutementaibackend.entity.Notification;
import com.stage.recrutementaibackend.entity.NotificationPreference;
import com.stage.recrutementaibackend.entity.NotificationPriority;
import com.stage.recrutementaibackend.entity.NotificationType;
import com.stage.recrutementaibackend.entity.Role;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.repository.NotificationPreferenceRepository;
import com.stage.recrutementaibackend.repository.NotificationRepository;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Gestion des notifications d'un utilisateur connecté (recruteur, manager ou
 * candidat). PHASE 1 : CRUD, lu/non lu, compteurs, recherche/pagination.
 * <p>
 * PHASE 2 : génération automatique branchée depuis les autres services via
 * {@link #notifierUtilisateur} (un destinataire précis, ex. le candidat d'une
 * candidature) et {@link #notifierEntreprise} (toute l'équipe de recrutement
 * d'une entreprise) — voir {@link CandidatureService} et
 * {@link EntretienService}. Les deux s'appuient sur {@link #creerSiAbsent}
 * pour garantir qu'un même événement (eventKey) n'est jamais notifié deux
 * fois à la même personne, même si le service appelant est invoqué plusieurs
 * fois (ex. recalcul répété du score IA).
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private static final Set<NotificationPriority> PRIORITES_A_TRAITER =
            Set.of(NotificationPriority.IMPORTANT, NotificationPriority.URGENT);

    /** Rôles considérés comme "équipe de recrutement" d'une entreprise (Phase 2). */
    private static final List<Role> ROLES_RECRUTEMENT = List.of(Role.RECRUTEUR, Role.MANAGER);

    private final NotificationRepository notificationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationPreferenceRepository notificationPreferenceRepository;
    private final EmailService emailService;

    public NotificationService(
            NotificationRepository notificationRepository,
            UtilisateurRepository utilisateurRepository,
            NotificationPreferenceRepository notificationPreferenceRepository,
            EmailService emailService
    ) {
        this.notificationRepository = notificationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.notificationPreferenceRepository = notificationPreferenceRepository;
        this.emailService = emailService;
    }

    public PageDto<NotificationResponse> rechercher(
            Long destinataireId,
            String recherche,
            String type,
            String priority,
            Boolean read,
            String tri,
            int page,
            int size
    ) {
        NotificationType typeFiltre = parseType(type);
        Set<NotificationPriority> prioritesFiltre = parsePriorities(priority);
        String rechercheNorm = normaliser(recherche);

        List<Notification> filtres = notificationRepository.findByDestinataireId(destinataireId).stream()
                .filter(n -> typeFiltre == null || typeFiltre.equals(n.getType()))
                .filter(n -> prioritesFiltre.isEmpty() || prioritesFiltre.contains(n.getPriority()))
                .filter(n -> read == null || read == n.isRead())
                .filter(n -> rechercheNorm.isBlank()
                        || normaliser(n.getTitle()).contains(rechercheNorm)
                        || normaliser(n.getMessage()).contains(rechercheNorm))
                .collect(Collectors.toList());

        trier(filtres, tri);

        long totalElements = filtres.size();
        int sizeSecurise = Math.max(1, size);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalElements / sizeSecurise));
        int pageSecurise = Math.min(Math.max(page, 0), Math.max(totalPages - 1, 0));
        int debut = Math.min(pageSecurise * sizeSecurise, filtres.size());
        int fin = Math.min(debut + sizeSecurise, filtres.size());

        List<NotificationResponse> contenu = filtres.subList(debut, fin).stream()
                .map(this::versReponse)
                .toList();

        return new PageDto<>(contenu, pageSecurise, sizeSecurise, totalElements, totalPages);
    }

    /**
     * Tri de la liste avant pagination (fonctionnalité ajoutée : la Phase 1
     * ne triait qu'implicitement par date décroissante). Même pattern que
     * {@link EntretienService#trier} : un switch sur le paramètre "tri" du
     * frontend, "recentes" (défaut) et "anciennes" par date de création,
     * "priorite" par niveau d'importance (URGENT > IMPORTANT > NORMAL) puis
     * par date décroissante à niveau égal.
     */
    private void trier(List<Notification> notifications, String tri) {
        Comparator<Notification> comparateur = switch (tri == null ? "" : tri) {
            case "anciennes" -> Comparator.comparing(Notification::getCreatedAt);
            case "priorite" -> Comparator
                    .comparing((Notification n) -> rangPriorite(n.getPriority()))
                    .reversed()
                    .thenComparing(Comparator.comparing(Notification::getCreatedAt).reversed());
            default -> Comparator.comparing(Notification::getCreatedAt).reversed();
        };

        notifications.sort(comparateur);
    }

    private int rangPriorite(NotificationPriority priority) {
        if (priority == null) {
            return 0;
        }
        return switch (priority) {
            case URGENT -> 2;
            case IMPORTANT -> 1;
            case NORMAL -> 0;
        };
    }

    public long getUnreadCount(Long destinataireId) {
        return notificationRepository.countByDestinataireIdAndReadFalse(destinataireId);
    }

    public long getTodayCount(Long destinataireId) {
        LocalDateTime debutJournee = LocalDate.now().atStartOfDay();
        return notificationRepository.countByDestinataireIdAndCreatedAtGreaterThanEqual(destinataireId, debutJournee);
    }

    public long getPriorityCount(Long destinataireId) {
        return notificationRepository.countByDestinataireIdAndReadFalseAndPriorityIn(destinataireId, PRIORITES_A_TRAITER);
    }

    public long getIaCount(Long destinataireId) {
        return notificationRepository.countByDestinataireIdAndReadFalseAndType(destinataireId, NotificationType.IA);
    }

    public NotificationResponse marquerLu(Long id, Long destinataireId) {
        Notification notification = trouverPourDestinataire(id, destinataireId);
        notification.setRead(true);
        return versReponse(notificationRepository.save(notification));
    }

    public NotificationResponse marquerNonLu(Long id, Long destinataireId) {
        Notification notification = trouverPourDestinataire(id, destinataireId);
        notification.setRead(false);
        return versReponse(notificationRepository.save(notification));
    }

    public long marquerToutLu(Long destinataireId) {
        List<Notification> nonLues = notificationRepository.findByDestinataireId(destinataireId).stream()
                .filter(n -> !n.isRead())
                .toList();

        nonLues.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(nonLues);

        return nonLues.size();
    }

    public void supprimer(Long id, Long destinataireId) {
        Notification notification = trouverPourDestinataire(id, destinataireId);
        notificationRepository.delete(notification);
    }

    /**
     * Création "manuelle" exposée par le controller (POST /api/notifications).
     * Le destinataire est TOUJOURS l'utilisateur authentifié courant, jamais
     * une valeur envoyée par le client — voir la Javadoc de
     * {@link com.stage.recrutementaibackend.dto.NotificationDtos.NotificationCreateRequest}.
     * Sert aussi de point d'entrée pour les Phases 2+ (candidature créée,
     * score IA élevé...) une fois le eventKey renseigné par l'appelant.
     */
    public NotificationResponse creer(NotificationCreateRequest request, Long destinataireId) {
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "TITRE_REQUIS", "Le titre de la notification est obligatoire.");
        }

        Notification notification = new Notification();
        notification.setDestinataireId(destinataireId);
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        notification.setType(parseType(request.getType()));
        if (notification.getType() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "TYPE_REQUIS", "Le type de la notification est obligatoire.");
        }

        Set<NotificationPriority> priorites = parsePriorities(request.getPriority());
        notification.setPriority(priorites.isEmpty() ? NotificationPriority.NORMAL : priorites.iterator().next());

        notification.setCandidatId(request.getCandidatId());
        notification.setCandidatureId(request.getCandidatureId());
        notification.setOffreId(request.getOffreId());
        notification.setEntretienId(request.getEntretienId());
        notification.setActionUrl(request.getActionUrl());
        notification.setAiGenerated(request.isAiGenerated());
        notification.setEventKey(request.getEventKey());

        if (!estTypeActivePourDestinataire(destinataireId, notification.getType())) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "CATEGORIE_DESACTIVEE",
                    "Les notifications de type " + notification.getType() + " sont désactivées dans vos préférences."
            );
        }

        Notification enregistree = creerSiAbsent(notification);

        if (enregistree == null) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "NOTIFICATION_DUPLIQUEE",
                    "Une notification identique existe déjà (eventKey=" + request.getEventKey() + ")."
            );
        }

        return versReponse(enregistree);
    }

    /**
     * Crée la notification uniquement si aucune notification portant la même
     * eventKey n'existe déjà (anti-duplication — voir sections 56/57 du
     * cahier des charges). À utiliser depuis les Phases 2+ (candidature créée,
     * score IA élevé, rappel d'entretien...). Ne fait rien et journalise si un
     * doublon est détecté.
     */
    public Notification creerSiAbsent(Notification notification) {
        if (notification.getEventKey() != null && notificationRepository.existsByEventKey(notification.getEventKey())) {
            log.debug("Notification ignorée (doublon eventKey={})", notification.getEventKey());
            return null;
        }

        if (!estTypeActivePourDestinataire(notification.getDestinataireId(), notification.getType())) {
            log.debug(
                    "Notification ignorée (catégorie {} désactivée par l'utilisateur id={})",
                    notification.getType(), notification.getDestinataireId()
            );
            return null;
        }

        Notification enregistree = notificationRepository.save(notification);
        log.info(
                "Notification créée id={} type={} priority={} destinataireId={} aiGenerated={}",
                enregistree.getId(), enregistree.getType(), enregistree.getPriority(),
                enregistree.getDestinataireId(), enregistree.isAiGenerated()
        );

        if (PRIORITES_A_TRAITER.contains(enregistree.getPriority())) {
            envoyerEmailSiPossible(enregistree);
        }

        return enregistree;
    }

    /**
     * Fonctionnalité ajoutée : en plus de la notification in-app, envoie un
     * vrai email pour les événements IMPORTANT/URGENT (changement de statut
     * de candidature, entretien planifié, décision manager, score IA
     * élevé...). Ne fait jamais échouer la création de la notification : un
     * destinataire introuvable ou un email manquant est simplement ignoré,
     * et {@link EmailService#envoyer} n'expose lui-même aucune exception.
     */
    private void envoyerEmailSiPossible(Notification notification) {
        utilisateurRepository.findById(notification.getDestinataireId())
                .map(Utilisateur::getEmail)
                .filter(email -> email != null && !email.isBlank())
                .ifPresent(email -> emailService.envoyer(
                        email,
                        notification.getTitle(),
                        (notification.getMessage() != null ? notification.getMessage() : notification.getTitle())
                                + "\n\n— Plateforme de Recrutement IA"
                ));
    }

    /**
     * PHASE 2 : notifie un utilisateur précis (ex. le candidat propriétaire
     * d'une candidature) d'un événement réel. Ne fait rien si destinataireId
     * est null (ex. candidature sans candidat rattaché) ou si un doublon
     * existe déjà pour cet eventKey (voir {@link #creerSiAbsent}).
     */
    public void notifierUtilisateur(
            Long destinataireId,
            NotificationType type,
            NotificationPriority priority,
            String title,
            String message,
            String actionUrl,
            Long candidatId,
            Long candidatureId,
            Long offreId,
            Long entretienId,
            boolean aiGenerated,
            String eventKey
    ) {
        if (destinataireId == null) {
            return;
        }

        Notification notification = new Notification();
        notification.setDestinataireId(destinataireId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setPriority(priority);
        notification.setCandidatId(candidatId);
        notification.setCandidatureId(candidatureId);
        notification.setOffreId(offreId);
        notification.setEntretienId(entretienId);
        notification.setActionUrl(actionUrl);
        notification.setAiGenerated(aiGenerated);
        notification.setEventKey(eventKey);

        creerSiAbsent(notification);
    }

    /**
     * PHASE 2 : notifie toute l'équipe de recrutement (recruteurs + managers)
     * d'une entreprise d'un événement réel (nouvelle candidature, score IA
     * élevé...). Le modèle actuel n'a pas de notion d'"offre assignée à un
     * recruteur précis" : on notifie donc tous les recruteurs/managers de
     * l'entreprise propriétaire de l'offre. Une notification distincte est
     * créée par destinataire, avec un eventKey suffixé par son id pour
     * rester unique (contrainte SQL) tout en évitant qu'un même événement
     * soit notifié deux fois à la même personne.
     */
    public void notifierEntreprise(
            Long entrepriseId,
            NotificationType type,
            NotificationPriority priority,
            String title,
            String message,
            String actionUrl,
            Long candidatId,
            Long candidatureId,
            Long offreId,
            Long entretienId,
            boolean aiGenerated,
            String eventKeyPrefix
    ) {
        if (entrepriseId == null) {
            return;
        }

        List<Utilisateur> destinataires =
                utilisateurRepository.findByEntrepriseIdAndRoleIn(entrepriseId, ROLES_RECRUTEMENT);

        for (Utilisateur destinataire : destinataires) {
            Notification notification = new Notification();
            notification.setDestinataireId(destinataire.getId());
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setType(type);
            notification.setPriority(priority);
            notification.setCandidatId(candidatId);
            notification.setCandidatureId(candidatureId);
            notification.setOffreId(offreId);
            notification.setEntretienId(entretienId);
            notification.setActionUrl(actionUrl);
            notification.setAiGenerated(aiGenerated);
            notification.setEventKey(eventKeyPrefix + "_U" + destinataire.getId());

            creerSiAbsent(notification);
        }
    }

    private Notification trouverPourDestinataire(Long id, Long destinataireId) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND,
                        "NOTIFICATION_INTROUVABLE",
                        "Notification introuvable avec l'id : " + id
                ));

        if (!notification.getDestinataireId().equals(destinataireId)) {
            throw new BusinessException(
                    HttpStatus.FORBIDDEN,
                    "ACCES_REFUSE",
                    "Cette notification ne vous appartient pas."
            );
        }

        return notification;
    }

    private NotificationResponse versReponse(Notification notification) {
        NotificationResponse reponse = new NotificationResponse();
        reponse.setId(notification.getId());
        reponse.setTitle(notification.getTitle());
        reponse.setMessage(notification.getMessage());
        reponse.setType(notification.getType() != null ? notification.getType().name() : null);
        reponse.setPriority(notification.getPriority() != null ? notification.getPriority().name() : null);
        reponse.setRead(notification.isRead());
        reponse.setCreatedAt(notification.getCreatedAt());
        reponse.setCandidatId(notification.getCandidatId());
        reponse.setCandidatureId(notification.getCandidatureId());
        reponse.setOffreId(notification.getOffreId());
        reponse.setEntretienId(notification.getEntretienId());
        reponse.setActionUrl(notification.getActionUrl());
        reponse.setAiGenerated(notification.isAiGenerated());
        return reponse;
    }

    private NotificationType parseType(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return NotificationType.valueOf(valeur.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "TYPE_INVALIDE", "Type de notification invalide : " + valeur);
        }
    }

    /**
     * Accepte une priorité seule (?priority=IMPORTANT) ou une liste séparée
     * par des virgules (?priority=IMPORTANT,URGENT), utilisée par le filtre
     * "Prioritaires" du frontend. Retourne un ensemble vide = pas de filtre.
     */
    private Set<NotificationPriority> parsePriorities(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return Set.of();
        }

        return Arrays.stream(valeur.split(","))
                .map(String::trim)
                .filter(part -> !part.isEmpty())
                .map(part -> {
                    try {
                        return NotificationPriority.valueOf(part.toUpperCase(Locale.ROOT));
                    } catch (IllegalArgumentException ex) {
                        throw new BusinessException(HttpStatus.BAD_REQUEST, "PRIORITE_INVALIDE", "Priorité de notification invalide : " + part);
                    }
                })
                .collect(Collectors.toSet());
    }

    /**
     * PHASE 4 : préférences de notification. L'absence de ligne en base
     * signifie "toutes les catégories activées" (comportement historique de
     * l'application) — on ne matérialise donc une ligne qu'au premier
     * enregistrement explicite de préférences par l'utilisateur, voir
     * {@link #mettreAJourPreferences}.
     */
    public NotificationPreferenceResponse obtenirPreferences(Long utilisateurId) {
        return notificationPreferenceRepository.findByUtilisateurId(utilisateurId)
                .map(this::versReponsePreferences)
                .orElseGet(() -> versReponsePreferences(new NotificationPreference()));
    }

    public NotificationPreferenceResponse mettreAJourPreferences(Long utilisateurId, NotificationPreferenceRequest request) {
        NotificationPreference preference = notificationPreferenceRepository.findByUtilisateurId(utilisateurId)
                .orElseGet(() -> {
                    NotificationPreference nouvelle = new NotificationPreference();
                    nouvelle.setUtilisateurId(utilisateurId);
                    return nouvelle;
                });

        preference.setCandidature(request.isCandidature());
        preference.setCandidat(request.isCandidat());
        preference.setEntretien(request.isEntretien());
        preference.setOffre(request.isOffre());
        preference.setIa(request.isIa());
        preference.setSysteme(request.isSysteme());
        preference.setAlerte(request.isAlerte());

        return versReponsePreferences(notificationPreferenceRepository.save(preference));
    }

    /**
     * Point d'entrée unique utilisé par {@link #creerSiAbsent} (donc par
     * toute la génération automatique, Phase 2+) et par {@link #creer}
     * (création manuelle) pour savoir si une catégorie est activée pour un
     * destinataire donné.
     */
    private boolean estTypeActivePourDestinataire(Long destinataireId, NotificationType type) {
        return notificationPreferenceRepository.findByUtilisateurId(destinataireId)
                .map(preference -> preference.estActive(type))
                .orElse(true);
    }

    private NotificationPreferenceResponse versReponsePreferences(NotificationPreference preference) {
        NotificationPreferenceResponse reponse = new NotificationPreferenceResponse();
        reponse.setCandidature(preference.isCandidature());
        reponse.setCandidat(preference.isCandidat());
        reponse.setEntretien(preference.isEntretien());
        reponse.setOffre(preference.isOffre());
        reponse.setIa(preference.isIa());
        reponse.setSysteme(preference.isSysteme());
        reponse.setAlerte(preference.isAlerte());
        return reponse;
    }

    private String normaliser(String valeur) {
        if (valeur == null) {
            return "";
        }
        return valeur.trim().toLowerCase(Locale.FRENCH)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }
}
