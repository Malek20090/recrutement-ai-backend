package com.stage.recrutementaibackend.repository;

import com.stage.recrutementaibackend.entity.AuthProvider;
import com.stage.recrutementaibackend.entity.OAuthAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OAuthAccountRepository extends JpaRepository<OAuthAccount, Long> {

    Optional<OAuthAccount> findByProviderAndProviderUserId(
            AuthProvider provider,
            String providerUserId
    );
}
