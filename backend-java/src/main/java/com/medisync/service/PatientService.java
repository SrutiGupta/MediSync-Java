package com.medisync.service;

import com.medisync.dto.CreatePatientRequest;
import com.medisync.dto.PatientResponse;
import com.medisync.dto.UpdatePatientRequest;
import com.medisync.exception.ApiException;
import com.medisync.model.Bed;
import com.medisync.model.Patient;
import com.medisync.model.User;
import com.medisync.repository.BedRepository;
import com.medisync.repository.PatientRepository;
import com.medisync.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Manages patient CRUD operations and real-time patient/queue broadcasts.
 * Mirrors {@code backend/controllers/patient.controller.js}.
 */
@Service
public class PatientService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10}$");

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final BedRepository bedRepository;
    private final SocketService socketService;

    public PatientService(
            PatientRepository patientRepository,
            UserRepository userRepository,
            BedRepository bedRepository,
            SocketService socketService
    ) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
        this.bedRepository = bedRepository;
        this.socketService = socketService;
    }

    public Patient createPatient(CreatePatientRequest request) {
        validateGender(request.getGender());

        String priority = request.getPriority() != null ? request.getPriority() : "normal";
        validatePriority(priority);

        String status = request.getStatus() != null ? request.getStatus() : "waiting";
        validateStatus(status);

        Patient patient = new Patient();
        patient.setName(request.getName());
        patient.setAge(request.getAge());
        patient.setGender(request.getGender());
        patient.setPhone(request.getPhone());
        patient.setDisease(request.getDisease());
        patient.setDoctorAssigned(request.getDoctorAssigned());
        patient.setBedAssigned(request.getBedAssigned());
        patient.setPriority(priority);
        patient.setArrivalTime(request.getArrivalTime() != null ? request.getArrivalTime() : Instant.now());
        patient.setStatus(status);
        patient.setAdmittedAt(request.getAdmittedAt());

        Patient saved = patientRepository.save(patient);

        socketService.emitToDashboard("patientCreated", saved);
        socketService.emitToDashboard("queueUpdated");
        socketService.emitToDashboard("dashboardUpdated");

        return saved;
    }

    public List<PatientResponse> getAllPatients() {
        List<Patient> patients = patientRepository.findAll();

        Set<String> doctorIds = patients.stream()
                .map(Patient::getDoctorAssigned)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<String> bedIds = patients.stream()
                .map(Patient::getBedAssigned)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, User> doctorsById = doctorIds.isEmpty()
                ? Map.of()
                : userRepository.findAllById(doctorIds).stream()
                        .collect(Collectors.toMap(User::getId, Function.identity()));

        Map<String, Bed> bedsById = bedIds.isEmpty()
                ? Map.of()
                : bedRepository.findAllById(bedIds).stream()
                        .collect(Collectors.toMap(Bed::getId, Function.identity()));

        return patients.stream()
                .map(p -> PatientResponse.from(
                        p,
                        p.getDoctorAssigned() != null ? doctorsById.get(p.getDoctorAssigned()) : null,
                        p.getBedAssigned() != null ? bedsById.get(p.getBedAssigned()) : null
                ))
                .toList();
    }

    public Patient getPatientById(String id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Patient not found"));
    }

    public Patient updatePatient(String id, UpdatePatientRequest request) {
        Patient patient = patientRepository.findById(id).orElse(null);
        if (patient == null) {
            return null;
        }

        if (request.getName() != null) {
            patient.setName(request.getName());
        }
        if (request.getAge() != null) {
            patient.setAge(request.getAge());
        }
        if (request.getGender() != null) {
            validateGender(request.getGender());
            patient.setGender(request.getGender());
        }
        if (request.getPhone() != null) {
            if (!PHONE_PATTERN.matcher(request.getPhone()).matches()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter a valid phone number");
            }
            patient.setPhone(request.getPhone());
        }
        if (request.getDisease() != null) {
            patient.setDisease(request.getDisease());
        }
        if (request.getDoctorAssigned() != null) {
            patient.setDoctorAssigned(request.getDoctorAssigned());
        }
        if (request.getBedAssigned() != null) {
            patient.setBedAssigned(request.getBedAssigned());
        }
        if (request.getPriority() != null) {
            validatePriority(request.getPriority());
            patient.setPriority(request.getPriority());
        }
        if (request.getArrivalTime() != null) {
            patient.setArrivalTime(request.getArrivalTime());
        }
        if (request.getStatus() != null) {
            validateStatus(request.getStatus());
            patient.setStatus(request.getStatus());
        }
        if (request.getAdmittedAt() != null) {
            patient.setAdmittedAt(request.getAdmittedAt());
        }

        Patient updated = patientRepository.save(patient);

        socketService.emitToDashboard("queueUpdated");
        socketService.emitToDashboard("dashboardUpdated");

        return updated;
    }

    public void deletePatient(String id) {
        patientRepository.deleteById(id);
    }

    private void validateGender(String gender) {
        if (!Patient.VALID_GENDERS.contains(gender)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid gender: " + gender);
        }
    }

    private void validatePriority(String priority) {
        if (!Patient.VALID_PRIORITIES.contains(priority)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid priority: " + priority);
        }
    }

    private void validateStatus(String status) {
        if (!Patient.VALID_STATUSES.contains(status)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid status: " + status);
        }
    }
}
