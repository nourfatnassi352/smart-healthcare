package tn.smarthealth.rest.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.smarthealth.rest.dto.Requetes.*;
import tn.smarthealth.rest.model.*;
import tn.smarthealth.rest.repo.*;

@Service
@Transactional
public class PortailService {

    private final PatientRepository patients;
    private final CreneauRepository creneaux;
    private final RendezVousRepository rdvs;
    private final OrdonnanceRepository ordonnances;
    private final AmbulanceRepository ambulances;

    public PortailService(PatientRepository patients, CreneauRepository creneaux, RendezVousRepository rdvs,
                          OrdonnanceRepository ordonnances, AmbulanceRepository ambulances) {
        this.patients = patients;
        this.creneaux = creneaux;
        this.rdvs = rdvs;
        this.ordonnances = ordonnances;
        this.ambulances = ambulances;
    }

    // ---------- Patients ----------
    public Patient patient(String id) {
        return patients.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Patient introuvable : " + id));
    }

    public Patient majProfil(String id, MiseAJourProfil m) {
        Patient p = patient(id);
        if (m.telephone() != null) p.setTelephone(m.telephone());
        if (m.email() != null) p.setEmail(m.email());
        if (m.adresse() != null) p.setAdresse(m.adresse());
        return patients.save(p);
    }

    public List<Ordonnance> ordonnances(String idPatient) {
        patient(idPatient);
        return ordonnances.findByIdPatientOrderByDateDesc(idPatient);
    }

    // ---------- Créneaux et rendez-vous ----------
    public List<Creneau> creneauxLibres(String idMedecin) {
        return idMedecin == null
                ? creneaux.findByLibreTrueOrderByDebutAsc()
                : creneaux.findByIdMedecinAndLibreTrueOrderByDebutAsc(idMedecin);
    }

    public List<RendezVous> rdvDuPatient(String idPatient) {
        patient(idPatient);
        return rdvs.findByIdPatientOrderByDateHeureDesc(idPatient);
    }

    public RendezVous rdv(Long id) {
        return rdvs.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Rendez-vous introuvable : " + id));
    }

    public RendezVous reserver(DemandeRdv d) {
        patient(d.idPatient());
        Creneau c = creneauLibre(d.creneauId());
        return enregistrer(d.idPatient(), c, d.motif(), TypeRdv.NORMAL);
    }

    public RendezVous modifier(Long id, DemandeRdv d) {
        RendezVous r = rdv(id);
        if (!r.getCreneauId().equals(d.creneauId())) {
            Creneau nouveau = creneauLibre(d.creneauId());
            liberer(r.getCreneauId());
            nouveau.setLibre(false);
            creneaux.save(nouveau);
            r.setCreneauId(nouveau.getId());
            r.setDateHeure(nouveau.getDebut());
            r.setIdMedecin(nouveau.getIdMedecin());
            r.setNomMedecin(nouveau.getNomMedecin());
        }
        if (d.motif() != null) r.setMotif(d.motif());
        return rdvs.save(r);
    }

    public void annuler(Long id) {
        RendezVous r = rdv(id);
        liberer(r.getCreneauId());
        rdvs.delete(r);
    }

    // ---------- Appels de l'orchestrateur (A) ----------
    public RendezVous rdvUrgence(DemandeUrgence d) {
        patient(d.idPatient());
        Creneau c = creneaux.findFirstByLibreTrueAndDebutAfterOrderByDebutAsc(LocalDateTime.now())
                .orElseThrow(() -> new CreneauPrisException("Aucun créneau libre pour l'urgence"));
        return enregistrer(d.idPatient(), c, d.motif(), TypeRdv.URGENCE);
    }

    public Ambulance demanderAmbulance(DemandeUrgence d) {
        patient(d.idPatient());
        return ambulances.save(new Ambulance(d.idPatient(), d.motif()));
    }

    // ---------- Outils internes ----------
    private Creneau creneauLibre(Long creneauId) {
        Creneau c = creneaux.findById(creneauId)
                .orElseThrow(() -> new RessourceIntrouvableException("Créneau introuvable : " + creneauId));
        if (!c.isLibre()) throw new CreneauPrisException("Créneau déjà réservé : " + creneauId);
        return c;
    }

    private RendezVous enregistrer(String idPatient, Creneau c, String motif, TypeRdv type) {
        c.setLibre(false);
        creneaux.save(c);
        RendezVous r = new RendezVous();
        r.setIdPatient(idPatient);
        r.setCreneauId(c.getId());
        r.setIdMedecin(c.getIdMedecin());
        r.setNomMedecin(c.getNomMedecin());
        r.setDateHeure(c.getDebut());
        r.setMotif(motif);
        r.setType(type);
        return rdvs.save(r);
    }

    private void liberer(Long creneauId) {
        creneaux.findById(creneauId).ifPresent(c -> {
            c.setLibre(true);
            creneaux.save(c);
        });
    }
}
