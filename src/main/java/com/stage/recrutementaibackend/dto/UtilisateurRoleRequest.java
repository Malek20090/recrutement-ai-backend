package com.stage.recrutementaibackend.dto;

import com.stage.recrutementaibackend.entity.Role;

public class UtilisateurRoleRequest {

    private Role role;

    public UtilisateurRoleRequest() {
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
