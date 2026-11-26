package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.WebAuthnCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WebAuthnCredentialRepository extends JpaRepository<WebAuthnCredential, Long> {

    Optional<WebAuthnCredential> findByCredentialId(String credentialId);

    List<WebAuthnCredential> findByUtilisateur_Id(Long utilisateurId);

    boolean existsByUtilisateur_Id(Long utilisateurId);
}
