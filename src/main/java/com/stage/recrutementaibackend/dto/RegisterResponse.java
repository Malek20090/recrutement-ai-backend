package com.stage.recrutementaibackend.dto;

import com.stage.recrutementaibackend.entity.Role;

public class RegisterResponse {

    private Long userId;
    private String email;
    private Role role;
    private String message;
    private boolean emailVerificationRequired;

    public RegisterResponse() {
    }

    public RegisterResponse(
            Long userId,
            String email,
            Role role,
            String message,
            boolean emailVerificationRequired
    ) {
        this.userId = userId;
        this.email = email;
        this.role = role;
        this.message = message;
        this.emailVerificationRequired = emailVerificationRequired;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isEmailVerificationRequired() {
        return emailVerificationRequired;
    }

    public void setEmailVerificationRequired(boolean emailVerificationRequired) {
        this.emailVerificationRequired = emailVerificationRequired;
    }
}
