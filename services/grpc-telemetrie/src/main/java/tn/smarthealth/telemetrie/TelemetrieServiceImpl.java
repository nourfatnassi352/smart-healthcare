package tn.smarthealth.telemetrie;

import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import tn.smarthealth.telemetrie.grpc.*;

public class TelemetrieServiceImpl extends TelemetrieServiceGrpc.TelemetrieServiceImplBase {

    /** Un abonné = l'observateur du client + la gravité minimum qu'il veut recevoir. */
    private record Abonne(StreamObserver<Alerte> observateur, Gravite graviteMin) {}

    private final CopyOnWriteArrayList<Abonne> abonnes = new CopyOnWriteArrayList<>();
    private final Map<String, Long> derniereAlerte = new ConcurrentHashMap<>();
    private static final long ANTI_REBOND_MS = 30_000;

    // ---------- Streaming CLIENT ----------
    @Override
    public StreamObserver<Mesure> envoyerMesures(StreamObserver<ResumeEnvoi> reponse) {
        return new StreamObserver<>() {
            private int recues = 0;
            private int alertes = 0;

            @Override
            public void onNext(Mesure m) {
                recues++;
                Gravite g = DetecteurSeuils.evaluer(m);
                if (g != Gravite.GRAVITE_INCONNUE && passeAntiRebond(m)) {
                    alertes++;
                    Alerte a = Alerte.newBuilder()
                            .setIdAlerte(UUID.randomUUID().toString())
                            .setIdPatient(m.getIdPatient())
                            .setType(m.getType())
                            .setValeur(m.getValeur())
                            .setGravite(g)
                            .setMessage(m.getType() + " = " + m.getValeur())
                            .setHorodatage(m.getHorodatage())
                            .build();
                    System.out.println("ALERTE " + g + " : " + a.getIdPatient() + " " + a.getMessage());
                    diffuser(a);
                }
            }

            @Override
            public void onError(Throwable t) {
                System.err.println("Capteur déconnecté : " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                reponse.onNext(ResumeEnvoi.newBuilder()
                        .setMesuresRecues(recues)
                        .setAlertesDeclenchees(alertes)
                        .build());
                reponse.onCompleted();
            }
        };
    }

    // ---------- Streaming SERVEUR ----------
    @Override
    public void suivreAlertes(FiltreAlertes filtre, StreamObserver<Alerte> reponse) {
        Abonne abonne = new Abonne(reponse, filtre.getGraviteMin());
        abonnes.add(abonne);
        System.out.println("Nouvel abonné aux alertes (total : " + abonnes.size() + ")");
        // si le client se déconnecte, on le retire de la liste
        ((ServerCallStreamObserver<Alerte>) reponse).setOnCancelHandler(() -> abonnes.remove(abonne));
        // on n'appelle PAS reponse.onCompleted() : le flux reste ouvert
    }

    private void diffuser(Alerte a) {
        for (Abonne ab : abonnes) {
            if (a.getGraviteValue() < ab.graviteMin().getNumber()) continue; // filtre
            try {
                ab.observateur().onNext(a);
            } catch (Exception e) {
                abonnes.remove(ab);
            }
        }
    }

    private boolean passeAntiRebond(Mesure m) {
        String cle = m.getIdPatient() + "|" + m.getType();
        long maintenant = System.currentTimeMillis();
        Long precedent = derniereAlerte.get(cle);
        if (precedent != null && maintenant - precedent < ANTI_REBOND_MS) return false;
        derniereAlerte.put(cle, maintenant);
        return true;
    }
}
