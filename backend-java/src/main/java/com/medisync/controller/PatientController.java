package com.medisync.controller;

import com.medisync.dto.CreatePatientRequest;
import com.medisync.dto.MessageResponse;
import com.medisync.dto.PatientResponse;
import com.medisync.dto.UpdatePatientRequest;
import com.medisync.model.Patient;
import com.medisync.security.RequireRoles;
import com.medisync.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes role-protected patient management endpoints under {@code /api/patients}.
 * Mirrors {@code backend/routes/patient.routes.js} and {@code backend/controllers/patient.controller.js}.
 */
@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping
    @RequireRoles({"receptionist", "admin"})
    public ResponseEntity<Patient> createPatient(@Valid @RequestBody CreatePatientRequest request) {
        Patient patient = patientService.createPatient(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(patient);
    }

    @GetMapping
    @RequireRoles({"doctor", "admin", "receptionist"})
    public ResponseEntity<List<PatientResponse>> getAllPatients() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable String id) {
        return ResponseEntity.ok(patientService.getPatientById(id));
    }

    @PutMapping("/{id}")
    @RequireRoles({"doctor", "admin"})
    public ResponseEntity<Patient> updatePatient(
            @PathVariable String id,
            @RequestBody UpdatePatientRequest request
    ) {
        return ResponseEntity.ok(patientService.updatePatient(id, request));
    }

    @DeleteMapping("/{id}")
    @RequireRoles({"admin"})
    public ResponseEntity<MessageResponse> deletePatient(@PathVariable String id) {
        patientService.deletePatient(id);
        return ResponseEntity.ok(new MessageResponse("Patient deleted"));
    }
}
