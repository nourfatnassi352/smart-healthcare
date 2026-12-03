package tn.smarthealth.rest.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Creneau {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String idMedecin;       // MED-01
    private String nomMedecin;      // Dr Jlassi
    private String specialite;
    private LocalDateTime debut;
    private boolean libre = true;

    public Creneau() {}

    public Creneau(String idMedecin, String nomMedecin, String specialite, LocalDateTime debut) {
        this.idMedecin = idMedecin;
        this.nomMedecin = nomMedecin;
        this.specialite = specialite;
        this.debut = debut;
    }

    public Long getId() { return id; }
    public String getIdMedecin() { return idMedecin; }
    public String getNomMedecin() { return nomMedecin; }
    public String getSpecialite() { return specialite; }
    public LocalDateTime getDebut() { return debut; }
    public boolean isLibre() { return libre; }
    public void setLibre(boolean libre) { this.libre = libre; }
}
