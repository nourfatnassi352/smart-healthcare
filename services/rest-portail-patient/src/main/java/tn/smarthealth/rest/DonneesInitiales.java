package tn.smarthealth.rest;

import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.smarthealth.rest.model.*;
import tn.smarthealth.rest.repo.*;

@Component
public class DonneesInitiales implements CommandLineRunner {

    private final PatientRepository patients;
    private final CreneauRepository creneaux;
    private final OrdonnanceRepository ordonnances;

    public DonneesInitiales(PatientRepository patients, CreneauRepository creneaux,
                            OrdonnanceRepository ordonnances) {
        this.patients = patients;
        this.creneaux = creneaux;
        this.ordonnances = ordonnances;
    }

    @Override
    public void run(String... args) {
        patients.save(new Patient("PAT-0001", "Ben Salah", "Amine", LocalDate.of(1959, 3, 12), "+216 20 000 001", "amine@exemple.tn", "Ariana"));
        patients.save(new Patient("PAT-0002", "Trabelsi", "Leila", LocalDate.of(1954, 7, 2), "+216 20 000 002", "leila@exemple.tn", "Tunis"));
        patients.save(new Patient("PAT-0003", "Gharbi", "Youssef", LocalDate.of(1981, 11, 20), "+216 20 000 003", "youssef@exemple.tn", "Sousse"));
        patients.save(new Patient("PAT-0004", "Haddad", "Sarra", LocalDate.of(1996, 1, 8), "+216 20 000 004", "sarra@exemple.tn", "Sfax"));
        patients.save(new Patient("PAT-0005", "Mansour", "Karim", LocalDate.of(1968, 5, 30), "+216 20 000 005", "karim@exemple.tn", "Bizerte"));

        String[][] medecins = {
                {"MED-01", "Dr Jlassi", "Cardiologie"},
                {"MED-02", "Dr Ayari", "Pneumologie"},
                {"MED-03", "Dr Sassi", "Médecine générale"}};
        int[] heures = {9, 10, 11, 14, 15};
        for (int jour = 1; jour <= 5; jour++) {
            for (String[] m : medecins) {
                for (int h : heures) {
                    creneaux.save(new Creneau(m[0], m[1], m[2], LocalDate.now().plusDays(jour).atTime(h, 0)));
                }
            }
        }

        ordonnances.save(new Ordonnance("PAT-0001", "Dr Jlassi", LocalDate.now().minusDays(20), "Bisoprolol 5 mg", "1 comprimé le matin"));
        ordonnances.save(new Ordonnance("PAT-0001", "Dr Jlassi", LocalDate.now().minusDays(80), "Furosémide 40 mg", "1 comprimé par jour"));
        ordonnances.save(new Ordonnance("PAT-0002", "Dr Jlassi", LocalDate.now().minusDays(10), "Amiodarone 200 mg", "1 comprimé par jour"));
        ordonnances.save(new Ordonnance("PAT-0003", "Dr Ayari", LocalDate.now().minusDays(35), "Salbutamol inhalateur", "2 bouffées si besoin"));
        ordonnances.save(new Ordonnance("PAT-0005", "Dr Ayari", LocalDate.now().minusDays(5), "Tiotropium", "1 inhalation par jour"));
    }
}
