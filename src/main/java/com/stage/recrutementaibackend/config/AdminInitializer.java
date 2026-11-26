package com.stage.recrutementaibackend.config;

import com.stage.recrutementaibackend.entity.Role;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Cree/reactive au demarrage 4 comptes de demonstration (admin, recruteur,
 * candidat, manager) avec des mots de passe simples et documentes dans ce
 * fichier. Pratique pour developper et faire une demo/soutenance en local,
 * mais dangereux si l'application est un jour exposee publiquement sans
 * desactiver ce composant : voir app.security.captcha (readme) et surtout
 * la propriete app.admin.seed-demo-accounts ci-dessous, a mettre a false
 * (variable d'environnement APP_ADMIN_SEED_DEMO_ACCOUNTS=false) avant toute
 * mise en ligne accessible publiquement.
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedDemoAccounts;

    public AdminInitializer(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.seed-demo-accounts:true}") boolean seedDemoAccounts
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedDemoAccounts = seedDemoAccounts;
    }

    @Override
    public void run(String... args) {
        if (!seedDemoAccounts) {
            log.info(
                    "AdminInitializer desactive (app.admin.seed-demo-accounts=false) : "
                            + "aucun compte de demonstration cree ou mis a jour."
            );
            return;
        }

        log.warn(
                "AdminInitializer actif : des comptes de demonstration a mots de passe "
                        + "simples (admin123, recruteur123, candidat123, manager123) sont "
                        + "crees/reactives. A desactiver (APP_ADMIN_SEED_DEMO_ACCOUNTS=false) "
                        + "avant toute mise en ligne accessible publiquement."
        );

        creerOuMettreAJourUtilisateur(
                "Plateforme",
                "Admin",
                "admin@recrutement-ai.com",
                "admin123",
                Role.ADMIN
        );
        creerOuMettreAJourUtilisateur(
                "Test",
                "Recruteur",
                "recruteur@recrutement-ai.com",
                "recruteur123",
                Role.RECRUTEUR
        );
        creerOuMettreAJourUtilisateur(
                "Test",
                "Candidat",
                "candidat@recrutement-ai.com",
                "candidat123",
                Role.CANDIDAT
        );
        creerOuMettreAJourUtilisateur(
                "Test",
                "Manager",
                "manager@recrutement-ai.com",
                "manager123",
                Role.MANAGER
        );
    }

    private void creerOuMettreAJourUtilisateur(
            String nom,
            String prenom,
            String email,
            String motDePasse,
            Role role
    ) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseGet(Utilisateur::new);
        boolean nouveau = utilisateur.getId() == null;
        boolean modifie = nouveau;

        if (!Objects.equals(utilisateur.getNom(), nom)) {
            utilisateur.setNom(nom);
            modifie = true;
        }
        if (!Objects.equals(utilisateur.getPrenom(), prenom)) {
            utilisateur.setPrenom(prenom);
            modifie = true;
        }
        if (!Objects.equals(utilisateur.getEmail(), email.toLowerCase())) {
            utilisateur.setEmail(email.toLowerCase());
            modifie = true;
        }
        if (nouveau || !passwordEncoder.matches(motDePasse, utilisateur.getMotDePasse())) {
            utilisateur.setMotDePasse(passwordEncoder.encode(motDePasse));
            modifie = true;
        }
        if (utilisateur.getRole() != role) {
            utilisateur.setRole(role);
            modifie = true;
        }
        if (!utilisateur.isActif()) {
            utilisateur.setActif(true);
            modifie = true;
        }

        if (modifie) {
            utilisateurRepository.save(utilisateur);
        }
    }
}
