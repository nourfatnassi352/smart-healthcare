package tn.smarthealth.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "feuilleDeSoins")
@XmlAccessorType(XmlAccessType.FIELD)
public class FeuilleDeSoins {
    private String numero;            // FS-2026-0001
    private String idPatient;
    private String matriculeCnam;
    private String idMedecin;
    private List<Acte> actes = new ArrayList<>();
    private double montantTotal;      // en DT
    private int taux;                 // 80, 50 ou 0 si droits fermés
    private double partCnam;
    private double partPatient;
    private String dateEmission;      // "2026-12-02"

    @XmlTransient                     // comme au TP : ce champ N'APPARAÎT PAS dans le XML
    private String noteInterne = "Contrôle automatique CNAM : conforme";

    public FeuilleDeSoins() {}

    public FeuilleDeSoins(String numero, String idPatient, String matriculeCnam, String idMedecin,
                          List<Acte> actes, double montantTotal, int taux,
                          double partCnam, double partPatient, String dateEmission) {
        this.numero = numero;
        this.idPatient = idPatient;
        this.matriculeCnam = matriculeCnam;
        this.idMedecin = idMedecin;
        this.actes = actes;
        this.montantTotal = montantTotal;
        this.taux = taux;
        this.partCnam = partCnam;
        this.partPatient = partPatient;
        this.dateEmission = dateEmission;
    }

    public String getNumero() { return numero; }
    public String getIdPatient() { return idPatient; }
    public double getPartCnam() { return partCnam; }
    public String getNoteInterne() { return noteInterne; }
}
