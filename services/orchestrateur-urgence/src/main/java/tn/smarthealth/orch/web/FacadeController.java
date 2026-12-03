package tn.smarthealth.orch.web;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.smarthealth.orch.clients.ClientCnam;
import tn.smarthealth.orch.soap.Acte;
import tn.smarthealth.orch.soap.FeuilleDeSoins;
import tn.smarthealth.orch.soap.LettreCle;
import tn.smarthealth.orch.soap.ReponseDroits;
import tn.smarthealth.orch.soap.TauxRemboursement;
import tn.smarthealth.orch.web.Dtos.*;
import tn.smarthealth.orch.workflow.ExecutionWorkflow;
import tn.smarthealth.orch.workflow.WorkflowUrgenceService;

@RestController
@RequestMapping("/orchestrateur")
public class FacadeController {

    private final ClientCnam cnam;
    private final WorkflowUrgenceService workflow;

    public FacadeController(ClientCnam cnam, WorkflowUrgenceService workflow) {
        this.cnam = cnam;
        this.workflow = workflow;
    }

    // JSON -> SOAP verifierDroitsCNAM -> JSON
    @GetMapping("/assurance/droits")
    public ResponseEntity<?> droits(@RequestParam String idPatient, @RequestParam String codeActe) {
        try {
            ReponseDroits d = cnam.verifierDroits(idPatient, LettreCle.valueOf(codeActe));
            int taux = d.getTaux() == TauxRemboursement.TAUX_80 ? 80 : 50;
            return ResponseEntity.ok(new DroitsDto(d.getIdPatient(), d.getMatriculeCnam(),
                    d.isCouvert(), taux, d.getFinDroits(), d.getMessage()));
        } catch (Exception e) {
            return erreur(e);
        }
    }

    // JSON -> SOAP emettreFeuilleDeSoins -> JSON
    @PostMapping("/assurance/feuilles-de-soins")
    public ResponseEntity<?> emettre(@RequestBody DemandeFeuilleDto demande) {
        try {
            List<Acte> actes = demande.actes().stream().map(a -> {
                Acte acte = new Acte();
                acte.setLettreCle(LettreCle.valueOf(a.lettreCle()));
                acte.setCoefficient(a.coefficient());
                acte.setLibelle(a.libelle());
                return acte;
            }).toList();
            FeuilleDeSoins f = cnam.emettreFeuille(demande.idPatient(), demande.idMedecin(), actes);
            return ResponseEntity.status(HttpStatus.CREATED).body(versDto(f));
        } catch (Exception e) {
            return erreur(e);
        }
    }

    // JSON -> SOAP consulterHistorique -> JSON
    @GetMapping("/assurance/historique/{idPatient}")
    public ResponseEntity<?> historique(@PathVariable String idPatient) {
        try {
            return ResponseEntity.ok(cnam.historique(idPatient).stream().map(this::versDto).toList());
        } catch (Exception e) {
            return erreur(e);
        }
    }

    // Journal des exécutions du workflow
    @GetMapping("/workflows")
    public List<ExecutionWorkflow> workflows() { return workflow.journal(); }

    private FeuilleDto versDto(FeuilleDeSoins f) {
        List<ActeDto> actes = f.getActes().stream()
                .map(a -> new ActeDto(a.getLettreCle().name(), a.getCoefficient(), a.getLibelle()))
                .toList();
        return new FeuilleDto(f.getNumero(), f.getIdPatient(), f.getIdMedecin(), actes,
                f.getMontantTotal(), f.getTaux(), f.getPartCnam(), f.getPartPatient(), f.getDateEmission());
    }

    private ResponseEntity<Map<String, String>> erreur(Exception e) {
        String msg = String.valueOf(e.getMessage());
        HttpStatus code = msg.contains("Patient inconnu") ? HttpStatus.NOT_FOUND : HttpStatus.BAD_GATEWAY;
        return ResponseEntity.status(code).body(Map.of("erreur", msg));
    }
}
