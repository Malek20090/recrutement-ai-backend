package com.stage.recrutementaibackend.config;

import com.stage.recrutementaibackend.service.OAuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final OAuthService oAuthService;
    private final String successUrl;

    public OAuth2AuthenticationSuccessHandler(
            OAuthService oAuthService,
            @Value("${frontend.oauth-success-url}") String successUrl
    ) {
        this.oAuthService = oAuthService;
        this.successUrl = successUrl;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        String code = oAuthService.handleOAuthSuccess(
                token.getAuthorizedClientRegistrationId(),
                token.getPrincipal()
        );
        String redirect = UriComponentsBuilder
                .fromUriString(successUrl)
                .queryParam("code", code)
                .build()
                .toUriString();
        response.sendRedirect(redirect);
    }
}
