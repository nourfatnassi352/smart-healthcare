package tn.smarthealth.soap.model;

public enum TauxRemboursement {
    TAUX_80(80), TAUX_50(50);

    private final int pourcentage;
    TauxRemboursement(int pourcentage) { this.pourcentage = pourcentage; }
    public int getPourcentage() { return pourcentage; }
}
