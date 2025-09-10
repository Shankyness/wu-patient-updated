package com.code.springboot_hello;

import com.code.model.Patient;
import com.code.repository.PatientRepository;
import com.code.service.PatientService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PatientServiceTest {

    @Mock
    private PatientRepository patientRepo;

    @InjectMocks
    private PatientService patientService;

    private Patient samplePatient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        samplePatient = new Patient();
        samplePatient.setId(1);
        samplePatient.setFullName("John Doe");
        samplePatient.setEmail("john@example.com");
        samplePatient.setPhone("1234567890");
        samplePatient.setDob(LocalDate.of(2000, 1, 1));
    }

    @Test
    void testGetAllPatients() {
        when(patientRepo.findAll()).thenReturn(List.of(samplePatient));

        List<Patient> result = patientService.getAllPatients();

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getFullName());
        verify(patientRepo, times(1)).findAll();
    }

    @Test
    void testGetPatientById_Found() {
        when(patientRepo.findById(1L)).thenReturn(Optional.of(samplePatient));

        Optional<Patient> result = patientService.getPatientById(1);

        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getFullName());
        verify(patientRepo, times(1)).findById(1L);
    }

    @Test
    void testGetPatientById_NotFound() {
        when(patientRepo.findById(99L)).thenReturn(Optional.empty());

        Optional<Patient> result = patientService.getPatientById(99);

        assertFalse(result.isPresent());
        verify(patientRepo, times(1)).findById(99L);
    }

    @Test
    void testSavePatient() {
        when(patientRepo.save(samplePatient)).thenReturn(samplePatient);

        Patient saved = patientService.savePatient(samplePatient);

        assertNotNull(saved);
        assertEquals("John Doe", saved.getFullName());
        verify(patientRepo, times(1)).save(samplePatient);
    }

    @Test
    void testDeletePatient() {
        doNothing().when(patientRepo).deleteById(1L);

        patientService.deletePatient(1);

        verify(patientRepo, times(1)).deleteById(1L);
    }

    @Test
    void testGetPatientsByNameAndAge() {
        int age = 23;
        LocalDate today = LocalDate.now();
        LocalDate dobFrom = today.minusYears(age + 1).plusDays(1);
        LocalDate dobTo = today.minusYears(age);

        when(patientRepo.findByFullNameAndDobBetween("John Doe", dobFrom, dobTo))
                .thenReturn(List.of(samplePatient));

        List<Patient> result = patientService.getPatientsByNameAndAge("John Doe", age);

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getFullName());

        verify(patientRepo, times(1))
                .findByFullNameAndDobBetween("John Doe", dobFrom, dobTo);
    }
}
