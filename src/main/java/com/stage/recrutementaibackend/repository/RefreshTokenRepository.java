package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /**
     * Fonctionnalité ajoutée (mot de passe oublié) : après une
     * réinitialisation réussie, on révoque toutes les sessions actives de
     * l'utilisateur, comme le fait toute vraie appli — un jeton volé avant
     * la réinitialisation ne doit plus permettre de rafraîchir un accès.
     */
    List<RefreshToken> findByUtilisateur_IdAndRevokedAtIsNull(Long utilisateurId);
}
