package tn.smarthealth.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import java.util.List;
import tn.smarthealth.soap.model.*;

@WebService(serviceName = "DossierCnamService",
            targetNamespace = "http://smarthealth.tn/cnam")
public class DossierCnamService {

    private final DonneesCnam donnees = new DonneesCnam();

    @WebMethod(operationName = "verifierDroitsCNAM")
    @WebResult(name = "droits")
    public ReponseDroits verifierDroitsCNAM(
            @WebParam(name = "idPatient") String idPatient,
            @WebParam(name = "codeActe") LettreCle codeActe) throws PatientInconnuException {
        Assure a = donnees.trouverAssure(idPatient);
        boolean couvert = a.droitsOuverts();
        TauxRemboursement taux = a.isMaladieChronique()
                ? TauxRemboursement.TAUX_80 : TauxRemboursement.TAUX_50;
        String message = couvert
                ? "Droits ouverts pour l'acte " + codeActe + " (" + taux.getPourcentage() + " %)"
                : "Droits fermés depuis le " + a.getFinDroits();
        return new ReponseDroits(idPatient, a.getMatricule(), couvert, taux,
                a.getFinDroits().toString(), message);
    }

    @WebMethod(operationName = "emettreFeuilleDeSoins")
    @WebResult(name = "feuille")
    public FeuilleDeSoins emettreFeuilleDeSoins(
            @WebParam(name = "idPatient") String idPatient,
            @WebParam(name = "idMedecin") String idMedecin,
            @WebParam(name = "actes") List<Acte> actes) throws PatientInconnuException {
        return donnees.creerFeuille(idPatient, idMedecin, actes);
    }

    @WebMethod(operationName = "consulterHistorique")
    @WebResult(name = "feuille")
    public List<FeuilleDeSoins> consulterHistorique(
            @WebParam(name = "idPatient") String idPatient) throws PatientInconnuException {
        return donnees.historique(idPatient);
    }

    @WebMethod(operationName = "comparerGaranties")
    @WebResult(name = "comparaison")
    public ComparaisonGaranties comparerGaranties(
            @WebParam(name = "numeroFeuille1") String numero1,
            @WebParam(name = "numeroFeuille2") String numero2) {
        return donnees.comparer(numero1, numero2);
    }
}
