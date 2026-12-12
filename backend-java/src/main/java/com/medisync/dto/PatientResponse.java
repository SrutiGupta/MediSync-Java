package com.medisync.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.medisync.model.Bed;
import com.medisync.model.Patient;
import com.medisync.model.User;

import java.time.Instant;

/**
 * Patient response DTO supporting populated {@code doctorAssigned} and {@code bedAssigned} references.
 */
public class PatientResponse {

    @JsonProperty("_id")
    private String id;
    private String name;
    private Integer age;
    private String gender;
    private String phone;
    private String disease;
    private Object doctorAssigned;
    private Object bedAssigned;
    private String priority;
    private Instant arrivalTime;
    private String status;
    private Instant admittedAt;
    private Instant createdAt;
    private Instant updatedAt;

    public PatientResponse() {
    }

    public static PatientResponse from(Patient patient, User doctor, Bed bed) {
        PatientResponse dto = new PatientResponse();
        dto.id = patient.getId();
        dto.name = patient.getName();
        dto.age = patient.getAge();
        dto.gender = patient.getGender();
        dto.phone = patient.getPhone();
        dto.disease = patient.getDisease();
        dto.doctorAssigned = doctor != null ? UserResponse.from(doctor) : patient.getDoctorAssigned();
        dto.bedAssigned = bed != null ? bed : patient.getBedAssigned();
        dto.priority = patient.getPriority();
        dto.arrivalTime = patient.getArrivalTime();
        dto.status = patient.getStatus();
        dto.admittedAt = patient.getAdmittedAt();
        dto.createdAt = patient.getCreatedAt();
        dto.updatedAt = patient.getUpdatedAt();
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

    public Object getDoctorAssigned() {
        return doctorAssigned;
    }

    public void setDoctorAssigned(Object doctorAssigned) {
        this.doctorAssigned = doctorAssigned;
    }

    public Object getBedAssigned() {
        return bedAssigned;
    }

    public void setBedAssigned(Object bedAssigned) {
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
