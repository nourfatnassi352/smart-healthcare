package tn.smarthealth.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "reponseDroits") // comme @XmlRootElement sur Compte au TP
@XmlAccessorType(XmlAccessType.FIELD)  // JAXB lit directement les champs
public class ReponseDroits {
    private String idPatient;
    private String matriculeCnam;
    private boolean couvert;
    private TauxRemboursement taux;
    private String finDroits;           // ex. "2027-12-31"
    private String message;

    public ReponseDroits() {}           // obligatoire pour JAXB

    public ReponseDroits(String idPatient, String matriculeCnam, boolean couvert,
                         TauxRemboursement taux, String finDroits, String message) {
        this.idPatient = idPatient;
        this.matriculeCnam = matriculeCnam;
        this.couvert = couvert;
        this.taux = taux;
        this.finDroits = finDroits;
        this.message = message;
    }

    public String getIdPatient() { return idPatient; }
    public String getMatriculeCnam() { return matriculeCnam; }
    public boolean isCouvert() { return couvert; }
    public TauxRemboursement getTaux() { return taux; }
    public String getFinDroits() { return finDroits; }
    public String getMessage() { return message; }
}
