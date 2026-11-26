package com.stage.recrutementaibackend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Fonctionnalité ajoutée : envoi de vrais emails, en plus de la cloche de
 * notifications in-app, pour les événements importants (changement de
 * statut de candidature, entretien planifié, décision manager...) — voir
 * {@link NotificationService#creerSiAbsent}.
 * <p>
 * Désactivé par défaut ({@code app.email.enabled=false}) tant qu'aucun vrai
 * serveur SMTP n'est configuré : dans ce cas, aucun appel réseau n'est même
 * tenté. Une fois activé, un échec d'envoi (SMTP injoignable, identifiants
 * invalides...) est uniquement journalisé — jamais remonté à l'appelant,
 * pour ne jamais faire échouer l'action métier (changement de statut,
 * décision manager...) à cause d'un problème d'email.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final boolean actif;
    private final String expediteur;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.email.enabled:false}") boolean actif,
            @Value("${app.email.from:no-reply@recrutement-ia.local}") String expediteur
    ) {
        this.mailSender = mailSender;
        this.actif = actif;
        this.expediteur = expediteur;
    }

    public boolean isActif() {
        return actif;
    }

    /**
     * Envoie un email simple. Ne lève jamais d'exception : un échec (SMTP
     * mal configuré, destinataire invalide...) est journalisé et ignoré.
     */
    public void envoyer(String destinataire, String sujet, String corps) {
        if (!actif) {
            log.debug("Email désactivé (app.email.enabled=false), non envoyé à {} : {}", destinataire, sujet);
            return;
        }

        if (destinataire == null || destinataire.isBlank()) {
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(expediteur);
            message.setTo(destinataire);
            message.setSubject(sujet != null ? sujet : "Notification");
            message.setText(corps != null ? corps : "");
            mailSender.send(message);
            log.info("Email envoyé à {} : {}", destinataire, sujet);
        } catch (RuntimeException exception) {
            // Couvre notamment org.springframework.mail.MailException (SMTP
            // injoignable, identifiants invalides...), qui hérite de
            // RuntimeException — jamais remonté à l'appelant.
            log.warn("Échec d'envoi d'email à {} ({}) : {}", destinataire, sujet, exception.getMessage());
        }
    }
}
