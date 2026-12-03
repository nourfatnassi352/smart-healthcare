package tn.smarthealth.rest.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.smarthealth.rest.model.Ambulance;

public interface AmbulanceRepository extends JpaRepository<Ambulance, Long> {}
