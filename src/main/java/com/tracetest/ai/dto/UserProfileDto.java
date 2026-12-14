package com.tracetest.ai.dto;

import com.tracetest.ai.entity.Role;

/**
 * Lightweight profile DTO for returning current authenticated user context to the frontend.
 */
public class UserProfileDto {

    private String email;
    private String fullName;
    private Role role;
    private String roleDisplay;

    public UserProfileDto() {
    }

    public UserProfileDto(String email, String fullName, Role role) {
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        if (role != null) {
            switch (role) {
                case ROLE_ADMIN:
                    this.roleDisplay = "Administrator";
                    break;
                case ROLE_AUTHOR:
                    this.roleDisplay = "Author";
                    break;
                case ROLE_USER:
                default:
                    this.roleDisplay = "User";
                    break;
            }
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getRoleDisplay() {
        return roleDisplay;
    }

    public void setRoleDisplay(String roleDisplay) {
        this.roleDisplay = roleDisplay;
    }
}
