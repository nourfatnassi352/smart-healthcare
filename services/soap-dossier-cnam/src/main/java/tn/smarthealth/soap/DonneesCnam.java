package tn.smarthealth.soap;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import tn.smarthealth.soap.model.*;

/** Base de données fictive en mémoire. */
public class DonneesCnam {

    private final Map<String, Assure> assures = new ConcurrentHashMap<>();
    private final Map<String, List<FeuilleDeSoins>> historiques = new ConcurrentHashMap<>();
    private final Map<String, FeuilleDeSoins> feuillesParNumero = new ConcurrentHashMap<>();
    private final AtomicInteger compteur = new AtomicInteger(0);

    public DonneesCnam() {
        LocalDate fin = LocalDate.of(2027, 12, 31);
        ajouter(new Assure("PAT-0001", "CNAM-10000001", "Ben Salah Amine", true, fin));
        ajouter(new Assure("PAT-0002", "CNAM-10000002", "Trabelsi Leila", true, fin));
        ajouter(new Assure("PAT-0003", "CNAM-10000003", "Gharbi Youssef", false, fin));
        ajouter(new Assure("PAT-0004", "CNAM-10000004", "Haddad Sarra", false, LocalDate.of(2026, 1, 31)));
        ajouter(new Assure("PAT-0005", "CNAM-10000005", "Mansour Karim", true, fin));

        // Une feuille déjà existante pour que l'historique ne soit pas vide
        try {
            creerFeuille("PAT-0001", "MED-01", List.of(
                    new Acte(LettreCle.CS, 1, "Consultation cardiologue"),
                    new Acte(LettreCle.K, 20, "Électrocardiogramme")));
        } catch (PatientInconnuException e) {
            throw new IllegalStateException(e);
        }
    }

    private void ajouter(Assure a) {
        assures.put(a.getIdPatient(), a);
        historiques.put(a.getIdPatient(), new ArrayList<>());
    }

    public Assure trouverAssure(String idPatient) throws PatientInconnuException {
        Assure a = assures.get(idPatient);
        if (a == null) throw new PatientInconnuException("Patient inconnu : " + idPatient);
        return a;
    }

    /** Valeur fictive d'une lettre-clé en dinars. */
    public static double valeurLettre(LettreCle l) {
        return switch (l) {
            case C -> 45;
            case CS -> 60;
            case V -> 55;
            case K -> 3;
            case B -> 0.5;
            case Z -> 2;
        };
    }

    public FeuilleDeSoins creerFeuille(String idPatient, String idMedecin, List<Acte> actes)
            throws PatientInconnuException {
        Assure a = trouverAssure(idPatient);
        if (actes == null || actes.isEmpty()) {
            throw new IllegalArgumentException("Une feuille de soins doit contenir au moins un acte");
        }
        double total = 0;
        for (Acte acte : actes) total += acte.getCoefficient() * valeurLettre(acte.getLettreCle());
        int taux = !a.droitsOuverts() ? 0 : (a.isMaladieChronique() ? 80 : 50);
        double partCnam = arrondir(total * taux / 100.0);
        double partPatient = arrondir(total - partCnam);
        String numero = String.format("FS-%d-%04d", LocalDate.now().getYear(), compteur.incrementAndGet());
        FeuilleDeSoins f = new FeuilleDeSoins(numero, idPatient, a.getMatricule(), idMedecin,
                new ArrayList<>(actes), arrondir(total), taux, partCnam, partPatient,
                LocalDate.now().toString());
        historiques.get(idPatient).add(f);
        feuillesParNumero.put(numero, f);
        return f;
    }

    public List<FeuilleDeSoins> historique(String idPatient) throws PatientInconnuException {
        trouverAssure(idPatient);   // lève l'erreur si inconnu
        return new ArrayList<>(historiques.get(idPatient));
    }

    public ComparaisonGaranties comparer(String numero1, String numero2) {
        FeuilleDeSoins f1 = feuillesParNumero.get(numero1);
        FeuilleDeSoins f2 = feuillesParNumero.get(numero2);
        if (f1 == null || f2 == null) throw new IllegalArgumentException("Feuille introuvable");
        return new ComparaisonGaranties(numero1, numero2, f1.getPartCnam(), f2.getPartCnam());
    }

    private static double arrondir(double x) { return Math.round(x * 100) / 100.0; }
}
