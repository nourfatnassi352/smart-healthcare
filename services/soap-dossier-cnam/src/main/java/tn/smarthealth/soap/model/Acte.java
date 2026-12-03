package tn.smarthealth.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class Acte {
    private LettreCle lettreCle;     // ex. K
    private double coefficient;      // ex. 20 → "K 20"
    private String libelle;          // ex. "Électrocardiogramme"

    public Acte() {}

    public Acte(LettreCle lettreCle, double coefficient, String libelle) {
        this.lettreCle = lettreCle;
        this.coefficient = coefficient;
        this.libelle = libelle;
    }

    public LettreCle getLettreCle() { return lettreCle; }
    public double getCoefficient() { return coefficient; }
    public String getLibelle() { return libelle; }
}
