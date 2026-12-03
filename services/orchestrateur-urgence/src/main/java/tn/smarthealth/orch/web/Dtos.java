package tn.smarthealth.orch.web;

import java.util.List;

/** Les formats JSON échangés avec le client Web (contrat 0.4 point 4). */
public final class Dtos {
    private Dtos() {}

    public record DroitsDto(String idPatient, String matriculeCnam, boolean couvert,
                            int taux, String finDroits, String message) {}

    public record ActeDto(String lettreCle, double coefficient, String libelle) {}

    public record DemandeFeuilleDto(String idPatient, String idMedecin, List<ActeDto> actes) {}

    public record FeuilleDto(String numero, String idPatient, String idMedecin, List<ActeDto> actes,
                             double montantTotal, int taux, double partCnam, double partPatient,
                             String dateEmission) {}
}
