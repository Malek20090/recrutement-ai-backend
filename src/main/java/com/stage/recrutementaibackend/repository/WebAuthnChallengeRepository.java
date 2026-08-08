package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.WebAuthnChallenge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WebAuthnChallengeRepository extends JpaRepository<WebAuthnChallenge, Long> {

    Optional<WebAuthnChallenge> findByChallengeHash(String challengeHash);
}
