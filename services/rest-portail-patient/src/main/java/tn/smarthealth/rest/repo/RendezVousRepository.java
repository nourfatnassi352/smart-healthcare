package tn.smarthealth.rest.repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.smarthealth.rest.model.RendezVous;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {
    List<RendezVous> findByIdPatientOrderByDateHeureDesc(String idPatient);
}
