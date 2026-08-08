package com.stage.recrutementaibackend.entity;

public enum Role {
    ADMIN,
    RECRUTEUR,
    MANAGER,
    CANDIDAT;

    public static Role fromPublicValue(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Le role est obligatoire.");
        }

        return switch (value.trim().toUpperCase()) {
            case "CANDIDATE", "CANDIDAT" -> CANDIDAT;
            case "RECRUITER", "RECRUTEUR" -> RECRUTEUR;
            case "MANAGER" -> MANAGER;
            case "ADMIN" -> ADMIN;
            default -> throw new IllegalArgumentException("Le role est invalide.");
        };
    }
}
