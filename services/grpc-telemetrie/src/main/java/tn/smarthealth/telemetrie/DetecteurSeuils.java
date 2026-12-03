package tn.smarthealth.telemetrie;

import tn.smarthealth.telemetrie.grpc.Gravite;
import tn.smarthealth.telemetrie.grpc.Mesure;

/** Règle métier : quand une mesure est-elle dangereuse ? (seuils fictifs pour la simulation) */
public class DetecteurSeuils {

    /** Renvoie la gravité de la mesure, ou GRAVITE_INCONNUE si elle est normale. */
    public static Gravite evaluer(Mesure m) {
        double v = m.getValeur();
        return switch (m.getType()) {
            case FREQUENCE_CARDIAQUE -> (v > 150 || v < 40) ? Gravite.CRITIQUE
                    : (v > 120) ? Gravite.ATTENTION : Gravite.GRAVITE_INCONNUE;
            case SPO2 -> (v < 90) ? Gravite.CRITIQUE
                    : (v < 94) ? Gravite.ATTENTION : Gravite.GRAVITE_INCONNUE;
            case FREQUENCE_RESPIRATOIRE -> (v > 30 || v < 8) ? Gravite.CRITIQUE : Gravite.GRAVITE_INCONNUE;
            case CHUTE -> (v > 2.5) ? Gravite.CRITIQUE : Gravite.GRAVITE_INCONNUE;
            default -> Gravite.GRAVITE_INCONNUE;
        };
    }
}
