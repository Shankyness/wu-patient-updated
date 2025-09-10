package com.code.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.code.exception.ResourceNotFoundException;
import com.code.model.Patient;
import com.code.service.PatientService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/papi")
public class PatientController {

	@Autowired
	PatientService patientService;

	@GetMapping("/patients")
	public List<Patient> getPatients(
	    @RequestParam(name = "name", required = false) String name,
	    @RequestParam(name = "page", required = false) Integer page
	) {
	    if (name != null && page != null) {
	        return patientService.getPatientsByNameAndAge(name, page);
	    } else {
	        return patientService.getAllPatients();
	    }
	}

	@GetMapping("/patients/{id}")
	public Patient getPatientById(@PathVariable("id") int id) throws ResourceNotFoundException {
		return patientService.getPatientById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient not found for this id :: " + id));
	}

	@PostMapping("/patients")
	public Patient saveOrder(@Valid @RequestBody Patient patient) {
		return patientService.savePatient(patient);
	}

	@PutMapping("/patients/{id}")
	public ResponseEntity<Patient> updatePatient(@PathVariable("id") int id,@Valid @RequestBody Patient patientDetails)
			throws ResourceNotFoundException {
		Patient patient = patientService.getPatientById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient not found for this id :: " + id));

		patient.setFullName(patientDetails.getFullName());
		patient.setEmail(patientDetails.getEmail());
		patient.setPhone(patientDetails.getPhone());
		patient.setDob(patientDetails.getDob());

		Patient updatedPatient = patientService.savePatient(patient);
		return ResponseEntity.ok(updatedPatient);
	}

	@DeleteMapping("/patients/{id}")
	public ResponseEntity<String> deletePatient(@PathVariable("id") int id) throws ResourceNotFoundException {
		Patient patient = patientService.getPatientById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient not found for this id :: " + id));

		patientService.deletePatient(id);
		return ResponseEntity.ok("Patient deleted successfully with id :: " + id);
	}

	@PatchMapping("/patients/{id}")
	public ResponseEntity<Patient> patchPatient(@PathVariable("id") int id, @RequestBody Patient patientDetails)
			throws ResourceNotFoundException {
		Patient patient = patientService.getPatientById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Patient not found for this id :: " + id));

		if (patientDetails.getFullName() != null) {
			patient.setFullName(patientDetails.getFullName());
		}
		if (patientDetails.getEmail() != null) {
			patient.setEmail(patientDetails.getEmail());
		}
		if (patientDetails.getPhone() != null) {
			patient.setPhone(patientDetails.getPhone());
		}
		if (patientDetails.getDob() != null) {
			patient.setDob(patientDetails.getDob());
		}

		Patient updatedPatient = patientService.savePatient(patient);
		return ResponseEntity.ok(updatedPatient);
	}

}