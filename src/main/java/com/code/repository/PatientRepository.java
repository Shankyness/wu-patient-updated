package com.code.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.code.model.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long>{

	@Query("SELECT p FROM Patient p WHERE p.fullName = :name AND FUNCTION('YEAR', p.dob) = :year")
	List<Patient> findByNameAndDobYear(@Param("name") String name, @Param("year") int year);
	
	// for finding patients currently having give age
	List<Patient> findByFullNameAndDobBetween(String fullName, LocalDate dobFrom, LocalDate dobTo);
	
}