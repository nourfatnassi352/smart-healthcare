package tn.smarthealth.rest.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Ordonnance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String idPatient;
    private String nomMedecin;
    private LocalDate date;
    private String medicaments;
    private String posologie;

    public Ordonnance() {}

    public Ordonnance(String idPatient, String nomMedecin, LocalDate date, String medicaments, String posologie) {
        this.idPatient = idPatient;
        this.nomMedecin = nomMedecin;
        this.date = date;
        this.medicaments = medicaments;
        this.posologie = posologie;
    }

    public Long getId() { return id; }
    public String getIdPatient() { return idPatient; }
    public String getNomMedecin() { return nomMedecin; }
    public LocalDate getDate() { return date; }
    public String getMedicaments() { return medicaments; }
    public String getPosologie() { return posologie; }
}
