package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    /**
     * Utilisé pour invalider les anciennes demandes non utilisées quand une
     * nouvelle demande de réinitialisation est faite pour le même compte.
     */
    List<PasswordResetToken> findByUtilisateur_IdAndUsedAtIsNull(Long utilisateurId);
}
