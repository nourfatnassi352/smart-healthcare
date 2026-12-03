package tn.smarthealth.rest.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class RendezVous {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String idPatient;
    private Long creneauId;
    private String idMedecin;
    private String nomMedecin;
    private LocalDateTime dateHeure;
    private String motif;
    @Enumerated(EnumType.STRING)
    private TypeRdv type;           // NORMAL ou URGENCE
    private String statut = "CONFIRME";

    public RendezVous() {}

    public Long getId() { return id; }
    public String getIdPatient() { return idPatient; }
    public void setIdPatient(String idPatient) { this.idPatient = idPatient; }
    public Long getCreneauId() { return creneauId; }
    public void setCreneauId(Long creneauId) { this.creneauId = creneauId; }
    public String getIdMedecin() { return idMedecin; }
    public void setIdMedecin(String idMedecin) { this.idMedecin = idMedecin; }
    public String getNomMedecin() { return nomMedecin; }
    public void setNomMedecin(String nomMedecin) { this.nomMedecin = nomMedecin; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public TypeRdv getType() { return type; }
    public void setType(TypeRdv type) { this.type = type; }
    public String getStatut() { return statut; }
}
