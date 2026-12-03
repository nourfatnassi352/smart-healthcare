package tn.smarthealth.rest.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.smarthealth.rest.model.Patient;

public interface PatientRepository extends JpaRepository<Patient, String> {}
