package com.medisync.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.medisync.model.Bed;
import com.medisync.model.Patient;

import java.time.Instant;

/**
 * Bed response DTO supporting either an unpopulated patient ID or a populated {@link Patient} object.
 */
public class BedResponse {

    @JsonProperty("_id")
    private String id;
    private String bedNumber;
    private String ward;
    private String status;
    private Object assignedPatient;
    private Instant createdAt;
    private Instant updatedAt;

    public BedResponse() {
    }

    public static BedResponse from(Bed bed, Patient populatedPatient) {
        BedResponse dto = new BedResponse();
        dto.id = bed.getId();
        dto.bedNumber = bed.getBedNumber();
        dto.ward = bed.getWard();
        dto.status = bed.getStatus();
        dto.assignedPatient = populatedPatient != null ? populatedPatient : bed.getAssignedPatient();
        dto.createdAt = bed.getCreatedAt();
        dto.updatedAt = bed.getUpdatedAt();
        return dto;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }

    public String getWard() {
        return ward;
    }

    public void setWard(String ward) {
        this.ward = ward;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Object getAssignedPatient() {
        return assignedPatient;
    }

    public void setAssignedPatient(Object assignedPatient) {
        this.assignedPatient = assignedPatient;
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
