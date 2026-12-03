package tn.smarthealth.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class Requetes {
    private Requetes() {}

    /** Corps de POST /api/rendez-vous et PUT /api/rendez-vous/{id} */
    public record DemandeRdv(@NotBlank String idPatient, @NotNull Long creneauId, String motif) {}

    /** Corps de POST /api/rendez-vous/urgence et POST /api/ambulances (contrat 0.4) */
    public record DemandeUrgence(@NotBlank String idPatient, String motif) {}

    /** Corps de PUT /api/patients/{id} */
    public record MiseAJourProfil(String telephone, String email, String adresse) {}
}
