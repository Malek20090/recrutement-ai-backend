package com.stage.recrutementaibackend.service;

import com.stage.recrutementaibackend.entity.Role;
import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.repository.UtilisateurRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur getUtilisateurById(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Utilisateur introuvable avec l'id : " + id
                        )
                );
    }

    public Utilisateur ajouterUtilisateur(Utilisateur utilisateur) {
        utilisateur.setEmail(normalizeEmail(utilisateur.getEmail()));
        verifierEmailUnique(utilisateur.getEmail(), null);
        if (utilisateur.getMotDePasse() != null && !utilisateur.getMotDePasse().startsWith("$2")) {
            utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        }
        return utilisateurRepository.save(utilisateur);
    }

    public Utilisateur modifierUtilisateur(
            Long id,
            Utilisateur utilisateurModifie
    ) {
        Utilisateur utilisateurExistant = getUtilisateurById(id);

        String normalizedEmail = normalizeEmail(utilisateurModifie.getEmail());
        verifierEmailUnique(normalizedEmail, id);

        utilisateurExistant.setNom(utilisateurModifie.getNom());
        utilisateurExistant.setPrenom(utilisateurModifie.getPrenom());
        utilisateurExistant.setEmail(normalizedEmail);
        utilisateurExistant.setTelephone(utilisateurModifie.getTelephone());
        utilisateurExistant.setRole(utilisateurModifie.getRole());
        utilisateurExistant.setActif(utilisateurModifie.isActif());

        if (utilisateurModifie.getMotDePasse() != null
                && !utilisateurModifie.getMotDePasse().isBlank()) {
            utilisateurExistant.setMotDePasse(
                    passwordEncoder.encode(utilisateurModifie.getMotDePasse())
            );
        }

        return utilisateurRepository.save(utilisateurExistant);
    }

    public Utilisateur modifierActif(
            Long id,
            boolean actif
    ) {
        Utilisateur utilisateur = getUtilisateurById(id);
        utilisateur.setActif(actif);
        return utilisateurRepository.save(utilisateur);
    }

    public Utilisateur modifierRole(
            Long id,
            Role role
    ) {
        if (role == null) {
            throw new RuntimeException("Le role est obligatoire");
        }

        Utilisateur utilisateur = getUtilisateurById(id);
        utilisateur.setRole(role);
        return utilisateurRepository.save(utilisateur);
    }

    public void supprimerUtilisateur(Long id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new RuntimeException(
                    "Utilisateur introuvable avec l'id : " + id
            );
        }

        utilisateurRepository.deleteById(id);
    }

    public Utilisateur login(
            String email,
            String motDePasse
    ) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));

        if (!utilisateur.isActif()) {
            throw new RuntimeException("Compte utilisateur inactif");
        }

        if (!passwordEncoder.matches(motDePasse, utilisateur.getMotDePasse())) {
            throw new BadCredentialsException("Bad credentials");
        }

        return utilisateur;
    }

    public String genererTokenSimple(Utilisateur utilisateur) {
        throw new UnsupportedOperationException("Utiliser JwtService pour generer un token signe.");
    }

    private void verifierEmailUnique(
            String email,
            Long utilisateurId
    ) {
        utilisateurRepository.findByEmailIgnoreCase(email).ifPresent(utilisateur -> {
            if (utilisateurId == null || !utilisateur.getId().equals(utilisateurId)) {
                throw new RuntimeException(
                        "Un utilisateur existe deja avec cet email : " + email
                );
            }
        });
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
