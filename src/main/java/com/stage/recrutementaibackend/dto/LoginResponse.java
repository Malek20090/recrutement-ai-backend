package com.stage.recrutementaibackend.dto;

import com.stage.recrutementaibackend.entity.Utilisateur;

public class LoginResponse {

    private UtilisateurResponse utilisateur;

    private String token;

    private String accessToken;

    private String refreshToken;

    private String tokenType = "Bearer";

    public LoginResponse() {
    }

    public LoginResponse(
            Utilisateur utilisateur,
            String token
    ) {
        this.utilisateur = new UtilisateurResponse(utilisateur);
        this.token = token;
        this.accessToken = token;
    }

    public LoginResponse(
            Utilisateur utilisateur,
            String accessToken,
            String refreshToken
    ) {
        this.utilisateur = new UtilisateurResponse(utilisateur);
        this.token = accessToken;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }

    public UtilisateurResponse getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(UtilisateurResponse utilisateur) {
        this.utilisateur = utilisateur;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }
}
