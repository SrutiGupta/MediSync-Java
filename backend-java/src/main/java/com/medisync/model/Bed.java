package com.medisync.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Set;

/**
 * Represents a hospital bed in the {@code beds} MongoDB collection.
 * Mirrors the Mongoose {@code Bed} schema.
 */
@Document(collection = "beds")
public class Bed {

    public static final Set<String> VALID_WARDS = Set.of("general", "ICU", "emergency");
    public static final Set<String> VALID_STATUSES = Set.of("available", "occupied", "maintenance");

    @Id
    @JsonProperty("_id")
    private String id;

    @Indexed(unique = true)
    private String bedNumber;

    private String ward;

    private String status = "available";

    /**
     * ObjectId string of the assigned {@link Patient}, or {@code null} when unassigned.
     */
    private String assignedPatient;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    public Bed() {
    }

    public Bed(String bedNumber, String ward) {
        this.bedNumber = bedNumber;
        this.ward = ward;
        this.status = "available";
        this.assignedPatient = null;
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

    public String getAssignedPatient() {
        return assignedPatient;
    }

    public void setAssignedPatient(String assignedPatient) {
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
