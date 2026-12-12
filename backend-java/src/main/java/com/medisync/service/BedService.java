package com.medisync.service;

import com.medisync.dto.AssignBedRequest;
import com.medisync.dto.BedResponse;
import com.medisync.dto.CreateBedRequest;
import com.medisync.dto.ReleaseBedRequest;
import com.medisync.dto.UpdateBedRequest;
import com.medisync.exception.ApiException;
import com.medisync.model.Bed;
import com.medisync.model.Patient;
import com.medisync.repository.BedRepository;
import com.medisync.repository.PatientRepository;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Manages hospital beds, atomic bed assignment, and patient discharge/release.
 * Mirrors {@code backend/controllers/bed.controller.js}.
 */
@Service
public class BedService {

    private final BedRepository bedRepository;
    private final PatientRepository patientRepository;
    private final MongoTemplate mongoTemplate;
    private final SocketService socketService;

    public BedService(
            BedRepository bedRepository,
            PatientRepository patientRepository,
            MongoTemplate mongoTemplate,
            SocketService socketService
    ) {
        this.bedRepository = bedRepository;
        this.patientRepository = patientRepository;
        this.mongoTemplate = mongoTemplate;
        this.socketService = socketService;
    }

    public Bed createBed(CreateBedRequest request) {
        if (!Bed.VALID_WARDS.contains(request.getWard())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid ward: " + request.getWard());
        }

        Bed bed = bedRepository.save(new Bed(request.getBedNumber(), request.getWard()));

        socketService.emitToDashboard("bedCreated", Map.of(
                "bedNumber", bed.getBedNumber(),
                "ward", bed.getWard()
        ));
        socketService.emitToDashboard("dashboardUpdated");

        return bed;
    }

    public List<BedResponse> getAllBeds() {
        List<Bed> beds = bedRepository.findAll();

        Set<String> patientIds = beds.stream()
                .map(Bed::getAssignedPatient)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, Patient> patientsById = patientIds.isEmpty()
                ? Map.of()
                : patientRepository.findAllById(patientIds).stream()
                        .collect(Collectors.toMap(Patient::getId, Function.identity()));

        return beds.stream()
                .map(bed -> {
                    Patient patient = bed.getAssignedPatient() != null
                            ? patientsById.get(bed.getAssignedPatient())
                            : null;
                    return BedResponse.from(bed, patient);
                })
                .toList();
    }

    public Bed assignBed(AssignBedRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Patient not found"));

        // Atomic conditional update ensures only an available bed can be claimed.
        Query query = new Query(Criteria.where("_id").is(request.getBedId()).and("status").is("available"));
        Update update = new Update()
                .set("status", "occupied")
                .set("assignedPatient", request.getPatientId());

        Bed bed = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Bed.class
        );

        if (bed == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Bed already occupied");
        }

        patient.setStatus("admitted");
        patient.setBedAssigned(request.getBedId());
        patient.setAdmittedAt(Instant.now());
        patientRepository.save(patient);

        socketService.emitToDashboard("bedAssigned", Map.of(
                "bedId", bed.getId(),
                "bedNumber", bed.getBedNumber(),
                "patientId", patient.getId(),
                "patientName", patient.getName()
        ));
        socketService.emitToDashboard("dashboardUpdated");

        return bed;
    }

    public void releaseBed(ReleaseBedRequest request) {
        Bed bed = bedRepository.findById(request.getBedId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bed not found"));

        String dischargedPatientName = null;
        if (bed.getAssignedPatient() != null) {
            Patient patient = patientRepository.findById(bed.getAssignedPatient()).orElse(null);
            if (patient != null) {
                dischargedPatientName = patient.getName();
                patient.setStatus("discharged");
                patient.setBedAssigned(null);
                patientRepository.save(patient);
            }
        }

        bed.setStatus("available");
        bed.setAssignedPatient(null);
        bedRepository.save(bed);

        socketService.emitToDashboard("patientDischarged", Map.of(
                "patientName", dischargedPatientName != null ? dischargedPatientName : "A patient",
                "bedNumber", bed.getBedNumber()
        ));
        socketService.emitToDashboard("bedReleased", Map.of("bedId", request.getBedId()));
        socketService.emitToDashboard("dashboardUpdated");
    }

    public BedResponse updateBed(String id, UpdateBedRequest request) {
        if (!Bed.VALID_STATUSES.contains(request.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid bed status: " + request.getStatus());
        }

        Bed bed = bedRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bed not found"));

        bed.setStatus(request.getStatus());
        Bed updated = bedRepository.save(bed);

        Patient populatedPatient = updated.getAssignedPatient() != null
                ? patientRepository.findById(updated.getAssignedPatient()).orElse(null)
                : null;

        return BedResponse.from(updated, populatedPatient);
    }

    public void deleteBed(String id) {
        Bed bed = bedRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bed not found"));

        bedRepository.delete(bed);

        socketService.emitToDashboard("bedDeleted", Map.of("bedNumber", bed.getBedNumber()));
        socketService.emitToDashboard("dashboardUpdated");
    }
}
