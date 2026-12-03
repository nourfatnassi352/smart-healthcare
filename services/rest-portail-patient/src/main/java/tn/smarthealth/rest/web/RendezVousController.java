package tn.smarthealth.rest.web;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.smarthealth.rest.dto.Requetes.DemandeRdv;
import tn.smarthealth.rest.dto.Requetes.DemandeUrgence;
import tn.smarthealth.rest.model.Ambulance;
import tn.smarthealth.rest.model.Creneau;
import tn.smarthealth.rest.model.RendezVous;
import tn.smarthealth.rest.service.PortailService;

@RestController
@RequestMapping("/api")
public class RendezVousController {

    private final PortailService service;

    public RendezVousController(PortailService service) { this.service = service; }

    @GetMapping("/creneaux")
    public List<Creneau> creneaux(@RequestParam(required = false) String medecinId) {
        return service.creneauxLibres(medecinId);
    }

    @GetMapping("/rendez-vous/{id}")
    public RendezVous lire(@PathVariable Long id) { return service.rdv(id); }

    @PostMapping("/rendez-vous")
    public ResponseEntity<RendezVous> creer(@Valid @RequestBody DemandeRdv demande) {
        RendezVous r = service.reserver(demande);
        return ResponseEntity.created(URI.create("/api/rendez-vous/" + r.getId())).body(r);   // 201
    }

    @PutMapping("/rendez-vous/{id}")
    public RendezVous modifier(@PathVariable Long id, @Valid @RequestBody DemandeRdv demande) {
        return service.modifier(id, demande);
    }

    @DeleteMapping("/rendez-vous/{id}")
    public ResponseEntity<Void> annuler(@PathVariable Long id) {
        service.annuler(id);
        return ResponseEntity.noContent().build();                                            // 204
    }

    // ----- appelés par l'orchestrateur (contrat 0.4) -----
    @PostMapping("/rendez-vous/urgence")
    public ResponseEntity<RendezVous> urgence(@Valid @RequestBody DemandeUrgence demande) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.rdvUrgence(demande));
    }

    @PostMapping("/ambulances")
    public ResponseEntity<Ambulance> ambulance(@Valid @RequestBody DemandeUrgence demande) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.demanderAmbulance(demande));
    }
}
