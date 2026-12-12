package com.medisync.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.medisync.model.User;

import java.time.Instant;

/**
 * Public user representation returned in auth responses and populated patient references.
 */
public class UserResponse {

    @JsonProperty("_id")
    private String id;
    private String name;
    private String email;
    private String role;
    private String department;
    private Instant createdAt;
    private Instant updatedAt;

    public UserResponse() {
    }

    public static UserResponse from(User user) {
        if (user == null) {
            return null;
        }
        UserResponse dto = new UserResponse();
        dto.id = user.getId();
        dto.name = user.getName();
        dto.email = user.getEmail();
        dto.role = user.getRole();
        dto.department = user.getDepartment();
        dto.createdAt = user.getCreatedAt();
        dto.updatedAt = user.getUpdatedAt();
        return dto;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
