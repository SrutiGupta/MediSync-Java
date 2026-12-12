package com.medisync.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for {@code PUT /api/beds/{id}}.
 */
public class UpdateBedRequest {

    @NotBlank(message = "status is required")
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
