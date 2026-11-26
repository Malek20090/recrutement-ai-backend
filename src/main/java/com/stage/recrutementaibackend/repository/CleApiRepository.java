package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.CleApi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CleApiRepository extends JpaRepository<CleApi, Long> {

    List<CleApi> findByUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);

    Optional<CleApi> findByHashAndActifTrue(String hash);
}
