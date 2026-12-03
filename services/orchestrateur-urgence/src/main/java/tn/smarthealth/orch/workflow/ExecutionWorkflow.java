package tn.smarthealth.orch.workflow;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class ExecutionWorkflow {

    public record Etape(String nom, String statut, String detail, String heure) {}

    private final String idPatient;
    private final String typeAlerte;
    private final String gravite;
    private final String debut;
    private String fin;
    private final List<Etape> etapes = new ArrayList<>();

    public ExecutionWorkflow(String idPatient, String typeAlerte, String gravite) {
        this.idPatient = idPatient;
        this.typeAlerte = typeAlerte;
        this.gravite = gravite;
        this.debut = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString();
    }

    public void etape(String nom, String statut, String detail) {
        etapes.add(new Etape(nom, statut, detail,
                LocalTime.now().truncatedTo(ChronoUnit.MILLIS).toString()));
        System.out.println("[WORKFLOW " + idPatient + "] " + nom + " -> " + statut
                + (detail != null ? " (" + detail + ")" : ""));
    }

    public void terminer() { this.fin = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString(); }

    // getters : Spring les utilise pour fabriquer le JSON
    public String getIdPatient() { return idPatient; }
    public String getTypeAlerte() { return typeAlerte; }
    public String getGravite() { return gravite; }
    public String getDebut() { return debut; }
    public String getFin() { return fin; }
    public List<Etape> getEtapes() { return etapes; }
}
