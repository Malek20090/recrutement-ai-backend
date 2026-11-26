package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.entity.AuditLog;
import com.stage.recrutementaibackend.entity.LoginHistory;
import com.stage.recrutementaibackend.repository.AuditLogRepository;
import com.stage.recrutementaibackend.repository.LoginHistoryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/**
 * Centralise l'écriture de l'historique de connexion et du journal d'audit
 * utilisés par la détection d'activité inhabituelle et le classement des
 * recruteurs.
 *
 * Principes de confidentialité (contrainte explicite) :
 *  - jamais d'IP en clair : uniquement un hash SHA-256 salé côté serveur ;
 *  - jamais de géolocalisation précise (aucun appel à un service de
 *    géolocalisation) ;
 *  - l'appareil/navigateur est réduit à un libellé générique (ex.
 *    "Chrome sur Windows"), jamais la chaîne User-Agent complète.
 *
 * Chaque écriture est isolée dans sa propre transaction (REQUIRES_NEW) afin
 * qu'un échec de journalisation ne puisse jamais faire échouer l'action
 * métier (connexion, changement de statut...) qu'elle observe.
 */
@Service
public class SecurityAuditService {

    private final LoginHistoryRepository loginHistoryRepository;
    private final AuditLogRepository auditLogRepository;
    private final String ipSalt;

    public SecurityAuditService(
            LoginHistoryRepository loginHistoryRepository,
            AuditLogRepository auditLogRepository,
            @Value("${app.security.audit.ip-salt}") String ipSalt
    ) {
        this.loginHistoryRepository = loginHistoryRepository;
        this.auditLogRepository = auditLogRepository;
        this.ipSalt = ipSalt;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void enregistrerConnexion(
            Long utilisateurId,
            String emailTentative,
            boolean succes,
            String motifEchec,
            String ipBrute,
            String userAgentBrut
    ) {
        try {
            LoginHistory entree = new LoginHistory();
            entree.setUtilisateurId(utilisateurId);
            entree.setEmailTentative(emailTentative);
            entree.setSucces(succes);
            entree.setMotifEchec(motifEchec);
            entree.setIpHash(hacherIp(ipBrute));
            entree.setAppareil(libelleAppareil(userAgentBrut));
            loginHistoryRepository.save(entree);
        } catch (RuntimeException exception) {
            // La journalisation ne doit jamais faire échouer une connexion.
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void enregistrerAction(Long utilisateurId, String action, String entite, Long entiteId, String details) {
        try {
            AuditLog entree = new AuditLog();
            entree.setUtilisateurId(utilisateurId);
            entree.setAction(action);
            entree.setEntite(entite);
            entree.setEntiteId(entiteId);
            entree.setDetails(details);
            auditLogRepository.save(entree);
        } catch (RuntimeException exception) {
            // La journalisation ne doit jamais faire échouer l'action métier.
        }
    }

    /**
     * Hash SHA-256 salé de l'adresse IP. Ne stocke jamais l'IP en clair et ne
     * fait aucune résolution de géolocalisation.
     */
    public String hacherIp(String ipBrute) {
        if (ipBrute == null || ipBrute.isBlank()) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((ipSalt + ":" + ipBrute.trim()).getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            return null;
        }
    }

    /**
     * Réduit un User-Agent brut à un libellé générique "Navigateur sur OS"
     * via une reconnaissance de mots-clés simple (aucune librairie externe,
     * aucune donnée sensible ou trop précise conservée).
     */
    public String libelleAppareil(String userAgentBrut) {
        if (userAgentBrut == null || userAgentBrut.isBlank()) {
            return "Inconnu";
        }
        String ua = userAgentBrut.toLowerCase(Locale.ROOT);

        String os;
        if (ua.contains("windows")) {
            os = "Windows";
        } else if (ua.contains("mac os") || ua.contains("macintosh")) {
            os = "macOS";
        } else if (ua.contains("android")) {
            os = "Android";
        } else if (ua.contains("iphone") || ua.contains("ipad") || ua.contains("ios")) {
            os = "iOS";
        } else if (ua.contains("linux")) {
            os = "Linux";
        } else {
            os = "OS inconnu";
        }

        String navigateur;
        if (ua.contains("edg/")) {
            navigateur = "Edge";
        } else if (ua.contains("chrome/") && !ua.contains("chromium")) {
            navigateur = "Chrome";
        } else if (ua.contains("firefox/")) {
            navigateur = "Firefox";
        } else if (ua.contains("safari/") && !ua.contains("chrome")) {
            navigateur = "Safari";
        } else {
            navigateur = "Navigateur inconnu";
        }

        return navigateur + " sur " + os;
    }
}
