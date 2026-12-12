package com.medisync.service;

import com.medisync.dto.CreatePatientRequest;
import com.medisync.dto.UpdatePatientRequest;
import com.medisync.exception.ApiException;
import com.medisync.model.Patient;
import com.medisync.repository.BedRepository;
import com.medisync.repository.PatientRepository;
import com.medisync.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BedRepository bedRepository;
    @Mock
    private SocketService socketService;

    private PatientService patientService;

    @BeforeEach
    void setUp() {
        patientService = new PatientService(patientRepository, userRepository, bedRepository, socketService);
    }

    @Test
    void createPatientAppliesDefaultsAndBroadcasts() {
        CreatePatientRequest request = new CreatePatientRequest();
        request.setName("Alice");
        request.setAge(34);
        request.setGender("female");
        request.setPhone("9876543210");
        request.setDisease("Fever");

        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> {
            Patient p = invocation.getArgument(0);
            p.setId("pat-1");
            return p;
        });

        Patient saved = patientService.createPatient(request);

        assertThat(saved.getPriority()).isEqualTo("normal");
        assertThat(saved.getStatus()).isEqualTo("waiting");
        assertThat(saved.getArrivalTime()).isNotNull();
        verify(socketService).emitToDashboard("patientCreated", saved);
        verify(socketService).emitToDashboard("queueUpdated");
        verify(socketService).emitToDashboard("dashboardUpdated");
    }

    @Test
    void updatePatientAppliesPartialFieldsAndBroadcasts() {
        Patient existing = new Patient();
        existing.setId("pat-1");
        existing.setName("Alice");
        existing.setPriority("normal");

        UpdatePatientRequest request = new UpdatePatientRequest();
        request.setPriority("emergency");

        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(existing));
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Patient updated = patientService.updatePatient("pat-1", request);

        assertThat(updated.getPriority()).isEqualTo("emergency");
        assertThat(updated.getName()).isEqualTo("Alice");
        verify(socketService).emitToDashboard("queueUpdated");
        verify(socketService).emitToDashboard("dashboardUpdated");
    }

    @Test
    void getPatientByIdThrowsWhenMissing() {
        when(patientRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.getPatientById("missing"))
                .isInstanceOf(ApiException.class)
                .hasMessage("Patient not found");
    }
}
