package tn.smarthealth.rest.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Ambulance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String idPatient;
    private String motif;
    private String statut = "ENVOYEE";
    private LocalDateTime demandeeLe = LocalDateTime.now();

    public Ambulance() {}

    public Ambulance(String idPatient, String motif) {
        this.idPatient = idPatient;
        this.motif = motif;
    }

    public Long getId() { return id; }
    public String getIdPatient() { return idPatient; }
    public String getMotif() { return motif; }
    public String getStatut() { return statut; }
    public LocalDateTime getDemandeeLe() { return demandeeLe; }
}
