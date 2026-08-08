package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.WebAuthnCredential;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WebAuthnCredentialRepository extends JpaRepository<WebAuthnCredential, Long> {
}
