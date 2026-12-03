package tn.smarthealth.graphql.model;

/** Tous les types du schéma. Les champs "patientId" servent seulement à faire le lien en Java. */
public final class Types {
    private Types() {}

    public record Patient(String id, String nom, String prenom, Integer age,
                          String serviceHospitalier, String pathologie, NiveauRisque niveauRisque) {}

    public record Constante(String patientId, String type, double valeur, String unite, String mesureLe) {}

    public record AlerteMedicale(String id, String patientId, String type, NiveauRisque gravite,
                                 Double valeur, String recueLe) {}

    public record Traitement(String patientId, String medicament, String posologie, String depuis) {}

    public record Soin(String patientId, String date, String acte, String medecin) {}

    public record FicheIntervention(String id, String patientId, String typeAlerte, NiveauRisque gravite,
                                    Double valeur, String couverture, String action,
                                    String referenceAction, String creeLe) {}

    public record FicheInput(String patientId, String typeAlerte, NiveauRisque gravite, Double valeur,
                             String couverture, String action, String referenceAction) {}

    public record FiltrePatients(String serviceHospitalier, String pathologie, NiveauRisque niveauRisque) {}
}
