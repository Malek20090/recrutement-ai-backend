package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.Role;
import com.stage.recrutementaibackend.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    /**
     * Recruteurs/managers d'une entreprise (Phase 2 : notifications
     * automatiques envoyées à toute l'équipe de recrutement propriétaire de
     * l'offre, faute de notion d'"offre assignée à un recruteur précis"
     * dans le modèle actuel).
     */
    List<Utilisateur> findByEntrepriseIdAndRoleIn(Long entrepriseId, Collection<Role> roles);
}
