package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.OAuthTemporaryCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OAuthTemporaryCodeRepository extends JpaRepository<OAuthTemporaryCode, Long> {

    Optional<OAuthTemporaryCode> findByCodeHash(String codeHash);
}
