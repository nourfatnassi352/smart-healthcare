package tn.smarthealth.graphql.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Service;
import tn.smarthealth.graphql.model.NiveauRisque;
import tn.smarthealth.graphql.model.Types.*;

@Service
public class DashboardService {

    private final List<Patient> patients = new CopyOnWriteArrayList<>();
    private final List<Constante> constantes = new CopyOnWriteArrayList<>();
    private final List<AlerteMedicale> alertes = new CopyOnWriteArrayList<>();
    private final List<Traitement> traitements = new CopyOnWriteArrayList<>();
    private final List<Soin> soins = new CopyOnWriteArrayList<>();
    private final List<FicheIntervention> fiches = new CopyOnWriteArrayList<>();
    private final AtomicInteger compteurFiches = new AtomicInteger(0);
    private final AtomicInteger compteurAlertes = new AtomicInteger(0);

    public DashboardService() {
        // Les 5 patients de la partie 0.2
        patients.add(new Patient("PAT-0001", "Ben Salah", "Amine", 67, "Cardiologie", "Insuffisance cardiaque", NiveauRisque.ELEVE));
        patients.add(new Patient("PAT-0002", "Trabelsi", "Leila", 72, "Cardiologie", "Arythmie", NiveauRisque.CRITIQUE));
        patients.add(new Patient("PAT-0003", "Gharbi", "Youssef", 45, "Pneumologie", "Asthme", NiveauRisque.MOYEN));
        patients.add(new Patient("PAT-0004", "Haddad", "Sarra", 30, "Médecine générale", "Aucune", NiveauRisque.FAIBLE));
        patients.add(new Patient("PAT-0005", "Mansour", "Karim", 58, "Pneumologie", "BPCO", NiveauRisque.ELEVE));

        // Constantes, traitements et soins fictifs
        String hier = LocalDate.now().minusDays(1).toString();
        for (Patient p : patients) {
            constantes.add(new Constante(p.id(), "FREQUENCE_CARDIAQUE", 78, "bpm", hier + "T08:00"));
            constantes.add(new Constante(p.id(), "SPO2", 97, "%", hier + "T08:00"));
            constantes.add(new Constante(p.id(), "TEMPERATURE", 36.8, "°C", hier + "T08:00"));
            constantes.add(new Constante(p.id(), "FREQUENCE_CARDIAQUE", 82, "bpm", hier + "T20:00"));
            for (int i = 1; i <= 12; i++) {
                soins.add(new Soin(p.id(), LocalDate.now().minusDays(i * 15L).toString(),
                        i % 2 == 0 ? "Consultation de suivi" : "Bilan sanguin", "Dr Sassi"));
            }
        }
        traitements.add(new Traitement("PAT-0001", "Bisoprolol 5 mg", "1 comprimé le matin", "2025-06-01"));
        traitements.add(new Traitement("PAT-0001", "Furosémide 40 mg", "1 comprimé par jour", "2025-09-15"));
        traitements.add(new Traitement("PAT-0002", "Amiodarone 200 mg", "1 comprimé par jour", "2026-02-10"));
        traitements.add(new Traitement("PAT-0003", "Salbutamol inhalateur", "2 bouffées si besoin", "2024-11-03"));
        traitements.add(new Traitement("PAT-0005", "Tiotropium", "1 inhalation par jour", "2026-05-20"));
    }

    // ---------- Requêtes ----------
    public Patient patient(String id) {
        return patients.stream().filter(p -> p.id().equals(id)).findFirst().orElse(null);
    }

    /** Filtrage dynamique : un critère null est ignoré. */
    public List<Patient> filtrer(FiltrePatients f) {
        if (f == null) return List.copyOf(patients);
        return patients.stream()
                .filter(p -> f.serviceHospitalier() == null || p.serviceHospitalier().equalsIgnoreCase(f.serviceHospitalier()))
                .filter(p -> f.pathologie() == null || p.pathologie().equalsIgnoreCase(f.pathologie()))
                .filter(p -> f.niveauRisque() == null || p.niveauRisque() == f.niveauRisque())
                .toList();
    }

    public List<Constante> constantes(String patientId, int dernieres) {
        return constantes.stream().filter(c -> c.patientId().equals(patientId))
                .sorted(Comparator.comparing(Constante::mesureLe).reversed())
                .limit(dernieres).toList();
    }

    public List<AlerteMedicale> alertes(String patientId, int dernieres) {
        return alertes.stream().filter(a -> a.patientId().equals(patientId))
                .sorted(Comparator.comparing(AlerteMedicale::recueLe).reversed())
                .limit(dernieres).toList();
    }

    public List<Traitement> traitements(String patientId) {
        return traitements.stream().filter(t -> t.patientId().equals(patientId)).toList();
    }

    /** Pagination : on saute "offset" éléments et on en prend "limit". */
    public List<Soin> historique(String patientId, int limit, int offset) {
        return soins.stream().filter(s -> s.patientId().equals(patientId))
                .sorted(Comparator.comparing(Soin::date).reversed())
                .skip(offset).limit(limit).toList();
    }

    public List<FicheIntervention> dernieresFiches(int dernieres) {
        return fiches.stream()
                .sorted(Comparator.comparing(FicheIntervention::creeLe).reversed())
                .limit(dernieres).toList();
    }

    // ---------- Mutation ----------
    public FicheIntervention creerFiche(FicheInput in) {
        if (patient(in.patientId()) == null) {
            throw new IllegalArgumentException("Patient inconnu : " + in.patientId());
        }
        String maintenant = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString();
        FicheIntervention f = new FicheIntervention("FI-" + compteurFiches.incrementAndGet(),
                in.patientId(), in.typeAlerte(), in.gravite(), in.valeur(), in.couverture(),
                in.action(), in.referenceAction(), maintenant);
        fiches.add(f);
        // l'alerte et la mesure apparaissent aussi dans le dossier du patient
        alertes.add(new AlerteMedicale("AL-" + compteurAlertes.incrementAndGet(), in.patientId(),
                in.typeAlerte(), in.gravite(), in.valeur(), maintenant));
        if (in.valeur() != null) {
            constantes.add(new Constante(in.patientId(), in.typeAlerte(), in.valeur(), "", maintenant));
        }
        return f;
    }
}
