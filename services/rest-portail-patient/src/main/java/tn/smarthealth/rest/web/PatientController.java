package tn.smarthealth.rest.web;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import tn.smarthealth.rest.dto.Requetes.MiseAJourProfil;
import tn.smarthealth.rest.model.Ordonnance;
import tn.smarthealth.rest.model.Patient;
import tn.smarthealth.rest.model.RendezVous;
import tn.smarthealth.rest.service.PortailService;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PortailService service;

    public PatientController(PortailService service) { this.service = service; }

    @GetMapping(value = "/{id}",
                produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public Patient profil(@PathVariable String id) { return service.patient(id); }

    @PutMapping("/{id}")
    public Patient majProfil(@PathVariable String id, @Valid @RequestBody MiseAJourProfil m) {
        return service.majProfil(id, m);
    }

    @GetMapping("/{id}/rendez-vous")
    public List<RendezVous> rendezVous(@PathVariable String id) { return service.rdvDuPatient(id); }

    @GetMapping(value = "/{id}/ordonnances",
                produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public List<Ordonnance> ordonnances(@PathVariable String id) { return service.ordonnances(id); }
}
