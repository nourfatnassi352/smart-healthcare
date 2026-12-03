package tn.smarthealth.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "comparaisonGaranties")
@XmlAccessorType(XmlAccessType.FIELD)
public class ComparaisonGaranties {
    private String numero1;
    private String numero2;
    private double partCnam1;
    private double partCnam2;
    private double difference;
    private String plusAvantageuse;     // numéro de la feuille la mieux remboursée

    public ComparaisonGaranties() {}

    public ComparaisonGaranties(String numero1, String numero2, double partCnam1, double partCnam2) {
        this.numero1 = numero1;
        this.numero2 = numero2;
        this.partCnam1 = partCnam1;
        this.partCnam2 = partCnam2;
        this.difference = Math.abs(partCnam1 - partCnam2);
        this.plusAvantageuse = partCnam1 >= partCnam2 ? numero1 : numero2;
    }
}
