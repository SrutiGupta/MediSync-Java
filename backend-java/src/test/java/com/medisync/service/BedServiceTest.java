package com.medisync.service;

import com.medisync.dto.AssignBedRequest;
import com.medisync.dto.CreateBedRequest;
import com.medisync.dto.ReleaseBedRequest;
import com.medisync.exception.ApiException;
import com.medisync.model.Bed;
import com.medisync.model.Patient;
import com.medisync.repository.BedRepository;
import com.medisync.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BedServiceTest {

    @Mock
    private BedRepository bedRepository;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private MongoTemplate mongoTemplate;
    @Mock
    private SocketService socketService;

    private BedService bedService;

    @BeforeEach
    void setUp() {
        bedService = new BedService(bedRepository, patientRepository, mongoTemplate, socketService);
    }

    @Test
    void createBedSavesAndBroadcastsEvents() {
        CreateBedRequest request = new CreateBedRequest();
        request.setBedNumber("ICU-101");
        request.setWard("ICU");

        when(bedRepository.save(any(Bed.class))).thenAnswer(invocation -> {
            Bed bed = invocation.getArgument(0);
            bed.setId("bed-1");
            return bed;
        });

        Bed created = bedService.createBed(request);

        assertThat(created.getId()).isEqualTo("bed-1");
        assertThat(created.getStatus()).isEqualTo("available");
        verify(socketService).emitToDashboard("bedCreated", Map.of("bedNumber", "ICU-101", "ward", "ICU"));
        verify(socketService).emitToDashboard("dashboardUpdated");
    }

    @Test
    void assignBedUpdatesPatientAtomicallyAndBroadcasts() {
        Patient patient = new Patient();
        patient.setId("pat-1");
        patient.setName("John Doe");
        patient.setStatus("waiting");

        Bed occupiedBed = new Bed("G-01", "general");
        occupiedBed.setId("bed-1");
        occupiedBed.setStatus("occupied");
        occupiedBed.setAssignedPatient("pat-1");

        AssignBedRequest request = new AssignBedRequest();
        request.setPatientId("pat-1");
        request.setBedId("bed-1");

        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(patient));
        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Bed.class)
        )).thenReturn(occupiedBed);

        Bed result = bedService.assignBed(request);

        assertThat(result.getStatus()).isEqualTo("occupied");
        assertThat(patient.getStatus()).isEqualTo("admitted");
        assertThat(patient.getBedAssigned()).isEqualTo("bed-1");
        assertThat(patient.getAdmittedAt()).isNotNull();
        verify(patientRepository).save(patient);
        verify(socketService).emitToDashboard(eq("bedAssigned"), any());
        verify(socketService).emitToDashboard("dashboardUpdated");
    }

    @Test
    void assignBedThrowsWhenBedAlreadyOccupied() {
        Patient patient = new Patient();
        patient.setId("pat-1");

        AssignBedRequest request = new AssignBedRequest();
        request.setPatientId("pat-1");
        request.setBedId("bed-1");

        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(patient));
        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Bed.class)
        )).thenReturn(null);

        assertThatThrownBy(() -> bedService.assignBed(request))
                .isInstanceOf(ApiException.class)
                .hasMessage("Bed already occupied");
    }

    @Test
    void releaseBedDischargesPatientAndFreesBed() {
        Bed bed = new Bed("G-01", "general");
        bed.setId("bed-1");
        bed.setStatus("occupied");
        bed.setAssignedPatient("pat-1");

        Patient patient = new Patient();
        patient.setId("pat-1");
        patient.setName("Jane Doe");
        patient.setStatus("admitted");
        patient.setBedAssigned("bed-1");

        ReleaseBedRequest request = new ReleaseBedRequest();
        request.setBedId("bed-1");

        when(bedRepository.findById("bed-1")).thenReturn(Optional.of(bed));
        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(patient));

        bedService.releaseBed(request);

        assertThat(patient.getStatus()).isEqualTo("discharged");
        assertThat(patient.getBedAssigned()).isNull();
        assertThat(bed.getStatus()).isEqualTo("available");
        assertThat(bed.getAssignedPatient()).isNull();
        verify(socketService).emitToDashboard("patientDischarged", Map.of("patientName", "Jane Doe", "bedNumber", "G-01"));
        verify(socketService).emitToDashboard("bedReleased", Map.of("bedId", "bed-1"));
        verify(socketService).emitToDashboard("dashboardUpdated");
    }
}
