package tn.smarthealth.graphql.web;

import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import tn.smarthealth.graphql.model.Types.*;
import tn.smarthealth.graphql.service.DashboardService;

@Controller
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) { this.service = service; }

    // ---------- type Query ----------
    @QueryMapping
    public Patient patient(@Argument String id) { return service.patient(id); }

    @QueryMapping
    public List<Patient> patients(@Argument FiltrePatients filtre) { return service.filtrer(filtre); }

    @QueryMapping
    public List<FicheIntervention> fichesIntervention(@Argument int dernieres) {
        return service.dernieresFiches(dernieres);
    }

    // ---------- type Mutation ----------
    @MutationMapping
    public FicheIntervention creerFicheIntervention(@Argument FicheInput input) {
        return service.creerFiche(input);
    }

    // ---------- champs imbriqués de Patient ----------
    @SchemaMapping(typeName = "Patient")
    public List<Constante> constantes(Patient patient, @Argument int dernieres) {
        return service.constantes(patient.id(), dernieres);
    }

    @SchemaMapping(typeName = "Patient")
    public List<AlerteMedicale> alertes(Patient patient, @Argument int dernieres) {
        return service.alertes(patient.id(), dernieres);
    }

    @SchemaMapping(typeName = "Patient")
    public List<Traitement> traitementEnCours(Patient patient) {
        return service.traitements(patient.id());
    }

    @SchemaMapping(typeName = "Patient")
    public List<Soin> historiqueSoins(Patient patient, @Argument int limit, @Argument int offset) {
        return service.historique(patient.id(), limit, offset);
    }

    // ---------- champ "patient" de FicheIntervention ----------
    @SchemaMapping(typeName = "FicheIntervention", field = "patient")
    public Patient patientDeLaFiche(FicheIntervention fiche) {
        return service.patient(fiche.patientId());
    }
}
