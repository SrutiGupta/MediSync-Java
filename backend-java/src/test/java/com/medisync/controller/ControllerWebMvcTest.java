package com.medisync.controller;

import com.medisync.config.WebMvcConfig;
import com.medisync.dto.AuthResponse;
import com.medisync.dto.UserResponse;
import com.medisync.model.User;
import com.medisync.repository.UserRepository;
import com.medisync.security.AuthInterceptor;
import com.medisync.security.JwtService;
import com.medisync.service.AuthService;
import com.medisync.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, PatientController.class})
@Import({WebMvcConfig.class, AuthInterceptor.class, JwtService.class})
class ControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void getLoginReturns405MethodNotAllowed() throws Exception {
        mockMvc.perform(get("/api/auth/login"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.message").value("Use POST /api/auth/login to log in."));
    }

    @Test
    void loginSetsHttpOnlyTokenCookieAndReturnsAuthPayload() throws Exception {
        UserResponse user = new UserResponse();
        user.setId("u1");
        user.setEmail("doc@hospital.com");
        user.setRole("doctor");

        when(authService.login(any())).thenReturn(new AuthResponse("Login successful", "jwt-token", user));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"doc@hospital.com\",\"password\":\"pass123\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("token=jwt-token")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.user.role").value("doctor"));
    }

    @Test
    void patientsEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Unauthorized. No token provided"));
    }

    @Test
    void deletePatientRejectsNonAdminRole() throws Exception {
        String token = jwtService.generateToken("doc-1");
        User doctor = new User("Dr. Bob", "bob@hospital.com", "doctor", "hash", null);
        doctor.setId("doc-1");

        when(userRepository.findById("doc-1")).thenReturn(Optional.of(doctor));

        mockMvc.perform(delete("/api/patients/pat-1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Access denied. You do not have permission"));
    }

    @Test
    void getAllPatientsAllowsDoctorRole() throws Exception {
        String token = jwtService.generateToken("doc-1");
        User doctor = new User("Dr. Bob", "bob@hospital.com", "doctor", "hash", null);
        doctor.setId("doc-1");

        when(userRepository.findById("doc-1")).thenReturn(Optional.of(doctor));
        when(patientService.getAllPatients()).thenReturn(List.of());

        mockMvc.perform(get("/api/patients")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }
}
