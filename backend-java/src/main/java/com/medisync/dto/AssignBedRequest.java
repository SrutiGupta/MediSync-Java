package com.medisync.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for {@code POST /api/beds/assign}.
 */
public class AssignBedRequest {

    @NotBlank(message = "patientId is required")
    private String patientId;

    @NotBlank(message = "bedId is required")
    private String bedId;

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getBedId() {
        return bedId;
    }

    public void setBedId(String bedId) {
        this.bedId = bedId;
    }
}
