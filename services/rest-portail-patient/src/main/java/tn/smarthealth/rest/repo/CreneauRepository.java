package tn.smarthealth.rest.repo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.smarthealth.rest.model.Creneau;

public interface CreneauRepository extends JpaRepository<Creneau, Long> {
    List<Creneau> findByLibreTrueOrderByDebutAsc();
    List<Creneau> findByIdMedecinAndLibreTrueOrderByDebutAsc(String idMedecin);
    Optional<Creneau> findFirstByLibreTrueAndDebutAfterOrderByDebutAsc(LocalDateTime apres);
}
