package tn.smarthealth.orch.workflow;

import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedDeque;
import org.springframework.stereotype.Service;
import tn.smarthealth.orch.clients.ClientCnam;
import tn.smarthealth.orch.clients.ClientDashboard;
import tn.smarthealth.orch.clients.ClientPortail;
import tn.smarthealth.orch.soap.LettreCle;
import tn.smarthealth.orch.soap.ReponseDroits;
import tn.smarthealth.orch.soap.TauxRemboursement;
import tn.smarthealth.telemetrie.grpc.Alerte;
import tn.smarthealth.telemetrie.grpc.Gravite;

@Service
public class WorkflowUrgenceService {

    private final ClientCnam cnam;
    private final ClientPortail portail;
    private final ClientDashboard dashboard;
    private final Deque<ExecutionWorkflow> journal = new ConcurrentLinkedDeque<>();

    public WorkflowUrgenceService(ClientCnam cnam, ClientPortail portail, ClientDashboard dashboard) {
        this.cnam = cnam;
        this.portail = portail;
        this.dashboard = dashboard;
    }

    public ExecutionWorkflow executer(Alerte alerte) {
        boolean critique = alerte.getGravite() == Gravite.CRITIQUE;
        String gravite = critique ? "CRITIQUE" : "ELEVE";     // vocabulaire du schéma GraphQL de B
        ExecutionWorkflow ex = new ExecutionWorkflow(alerte.getIdPatient(), alerte.getType().name(), gravite);
        ex.etape("gRPC alerte reçue", "OK", alerte.getMessage());

        // ---- Étape 2 : couverture CNAM (SOAP). Plan B si le service ne répond pas ----
        String couverture;
        try {
            ReponseDroits d = cnam.verifierDroits(alerte.getIdPatient(), LettreCle.V); // V = visite à domicile
            int taux = d.getTaux() == TauxRemboursement.TAUX_80 ? 80 : 50;
            couverture = d.isCouvert() ? "Couvert " + taux + " %" : "Non couvert";
            ex.etape("SOAP verifierDroitsCNAM", "OK", couverture);
        } catch (Exception e) {
            couverture = "A verifier";
            ex.etape("SOAP verifierDroitsCNAM", "ECHEC", e.getMessage());
        }

        // ---- Étape 3 : décision + action (REST) ----
        String action = critique ? "AMBULANCE" : "RDV_URGENCE";
        String reference = null;
        try {
            Map<?, ?> r = critique
                    ? portail.demanderAmbulance(alerte.getIdPatient(), alerte.getMessage())
                    : portail.rdvUrgence(alerte.getIdPatient(), alerte.getMessage());
            reference = String.valueOf(r.get("id"));
            ex.etape("REST " + action, "OK", "référence " + reference);
        } catch (Exception e) {
            ex.etape("REST " + action, "ECHEC", e.getMessage());
            action = "A_TRAITER_MANUELLEMENT";
        }

        // ---- Étape 4 : fiche d'intervention sur le tableau de bord (GraphQL) ----
        Map<String, Object> input = new HashMap<>();
        input.put("patientId", alerte.getIdPatient());
        input.put("typeAlerte", alerte.getType().name());
        input.put("gravite", gravite);
        input.put("valeur", alerte.getValeur());
        input.put("couverture", couverture);
        input.put("action", action);
        input.put("referenceAction", reference);
        try {
            dashboard.creerFiche(input);
            ex.etape("GraphQL creerFicheIntervention", "OK", null);
        } catch (Exception e) {
            ex.etape("GraphQL creerFicheIntervention", "ECHEC", e.getMessage());
        }

        ex.terminer();
        journal.addFirst(ex);
        while (journal.size() > 50) journal.removeLast();   // on garde les 50 derniers
        return ex;
    }

    public List<ExecutionWorkflow> journal() { return new ArrayList<>(journal); }
}
