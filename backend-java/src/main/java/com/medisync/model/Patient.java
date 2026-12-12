package com.medisync.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Set;

/**
 * Represents a hospital patient in the {@code patients} MongoDB collection.
 * Mirrors the Mongoose {@code Patient} schema.
 */
@Document(collection = "patients")
public class Patient {

    public static final Set<String> VALID_GENDERS = Set.of("male", "female", "other");
    public static final Set<String> VALID_PRIORITIES = Set.of("emergency", "serious", "normal");
    public static final Set<String> VALID_STATUSES = Set.of("waiting", "admitted", "discharged");

    @Id
    @JsonProperty("_id")
    private String id;

    private String name;

    private Integer age;

    private String gender;

    private String phone;

    private String disease;

    /**
     * ObjectId string of the assigned doctor ({@link User}).
     */
    private String doctorAssigned;

    /**
     * ObjectId string of the assigned {@link Bed}.
     */
    private String bedAssigned;

    private String priority = "normal";

    private Instant arrivalTime = Instant.now();

    private String status = "waiting";

    private Instant admittedAt;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    public Patient() {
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

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String disease) {
        this.disease = disease;
    }

    public String getDoctorAssigned() {
        return doctorAssigned;
    }

    public void setDoctorAssigned(String doctorAssigned) {
        this.doctorAssigned = doctorAssigned;
    }

    public String getBedAssigned() {
        return bedAssigned;
    }

    public void setBedAssigned(String bedAssigned) {
        this.bedAssigned = bedAssigned;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Instant getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(Instant arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getAdmittedAt() {
        return admittedAt;
    }

    public void setAdmittedAt(Instant admittedAt) {
        this.admittedAt = admittedAt;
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
