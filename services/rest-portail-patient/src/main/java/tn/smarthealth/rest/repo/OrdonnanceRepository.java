package tn.smarthealth.rest.repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.smarthealth.rest.model.Ordonnance;

public interface OrdonnanceRepository extends JpaRepository<Ordonnance, Long> {
    List<Ordonnance> findByIdPatientOrderByDateDesc(String idPatient);
}
