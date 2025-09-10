package com.code.springboot_hello;

import com.code.model.Patient;
import com.code.service.PatientService;
import com.code.controller.PatientController;
import com.code.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(PatientController.class)
class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PatientService patientService;

    @Autowired
    private ObjectMapper objectMapper;

    // Helper method to create a sample Patient
    private Patient getSamplePatient() {
        Patient patient = new Patient();
        patient.setId(1);
        patient.setFullName("John Doe");
        patient.setEmail("john@exampl.com");
        patient.setPhone("1234567890");
        patient.setDob(LocalDate.of(1990, 1, 1));
        return patient;
    }

    @Test
    void testGetAllPatients() throws Exception {
        Patient patient = getSamplePatient();
        when(patientService.getAllPatients()).thenReturn(List.of(patient));

        mockMvc.perform(get("/papi/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("John Doe"));
    }

    @Test
    void testGetPatientsByNameAndPage() throws Exception {
        Patient patient = getSamplePatient();
        when(patientService.getPatientsByNameAndAge("John", 1)).thenReturn(List.of(patient));

        mockMvc.perform(get("/papi/patients")
                        .param("name", "John")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("John Doe"));
    }

    @Test
    void testGetPatientById_Found() throws Exception {
        Patient patient = getSamplePatient();
        when(patientService.getPatientById(1)).thenReturn(Optional.of(patient));

        mockMvc.perform(get("/papi/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("John Doe"));
    }

    @Test
    void testGetPatientById_NotFound() throws Exception {
        when(patientService.getPatientById(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/papi/patients/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testSavePatient() throws Exception {
        Patient patient = getSamplePatient();
        when(patientService.savePatient(any(Patient.class))).thenReturn(patient);

        mockMvc.perform(post("/papi/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patient)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("John Doe"));
    }

    @Test
    void testUpdatePatient() throws Exception {
        Patient existingPatient = getSamplePatient();
        Patient updatedPatient = getSamplePatient();
        updatedPatient.setFullName("Updated Name");

        when(patientService.getPatientById(1)).thenReturn(Optional.of(existingPatient));
        when(patientService.savePatient(any(Patient.class))).thenReturn(updatedPatient);

        mockMvc.perform(put("/papi/patients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedPatient)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Updated Name"));
    }

    @Test
    void testDeletePatient() throws Exception {
        Patient patient = getSamplePatient();
        when(patientService.getPatientById(1)).thenReturn(Optional.of(patient));
        doNothing().when(patientService).deletePatient(1);

        mockMvc.perform(delete("/papi/patients/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Patient deleted successfully with id :: 1"));
    }

    @Test
    void testPatchPatient() throws Exception {
        Patient existingPatient = getSamplePatient();
        Patient patchDetails = new Patient();
        patchDetails.setFullName("Patched Name");

        Patient patchedPatient = getSamplePatient();
        patchedPatient.setFullName("Patched Name");

        when(patientService.getPatientById(1)).thenReturn(Optional.of(existingPatient));
        when(patientService.savePatient(any(Patient.class))).thenReturn(patchedPatient);

        mockMvc.perform(patch("/papi/patients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Patched Name"));
    }
}
