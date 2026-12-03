package tn.smarthealth.soap;

import java.time.LocalDate;

/** Un assuré CNAM (classe interne, n'apparaît pas dans le WSDL). */
public class Assure {
    private final String idPatient;
    private final String matricule;
    private final String nom;
    private final boolean maladieChronique;   // true = taux 80 %
    private final LocalDate finDroits;

    public Assure(String idPatient, String matricule, String nom,
                  boolean maladieChronique, LocalDate finDroits) {
        this.idPatient = idPatient;
        this.matricule = matricule;
        this.nom = nom;
        this.maladieChronique = maladieChronique;
        this.finDroits = finDroits;
    }

    public boolean droitsOuverts() { return !finDroits.isBefore(LocalDate.now()); }
    public String getIdPatient() { return idPatient; }
    public String getMatricule() { return matricule; }
    public String getNom() { return nom; }
    public boolean isMaladieChronique() { return maladieChronique; }
    public LocalDate getFinDroits() { return finDroits; }
}
