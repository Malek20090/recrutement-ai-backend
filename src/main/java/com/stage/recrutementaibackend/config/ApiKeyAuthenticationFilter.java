package com.stage.recrutementaibackend.config;

import com.stage.recrutementaibackend.entity.Utilisateur;
import com.stage.recrutementaibackend.service.CleApiService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Authentification par clé API développeur (en-tête X-Api-Key), en
 * alternative au Bearer JWT — voir Admin > Paramètres > Intégrations.
 * Ne fait rien si une authentification est déjà présente (ex. JWT déjà
 * validé par JwtAuthenticationFilter) ni si l'en-tête est absent : une
 * requête sans Authorization ni X-Api-Key reste anonyme et retombe sur
 * anyRequest().authenticated() dans SecurityConfig.
 */
@Component
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final String EN_TETE_CLE_API = "X-Api-Key";

    private final CleApiService cleApiService;

    public ApiKeyAuthenticationFilter(CleApiService cleApiService) {
        this.cleApiService = cleApiService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String cleApi = request.getHeader(EN_TETE_CLE_API);
        if (cleApi != null
                && !cleApi.isBlank()
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            Optional<Utilisateur> utilisateur = cleApiService.utilisateurPourCle(cleApi);
            if (utilisateur.isPresent()) {
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                String.valueOf(utilisateur.get().getId()),
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + utilisateur.get().getRole()))
                        );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}
