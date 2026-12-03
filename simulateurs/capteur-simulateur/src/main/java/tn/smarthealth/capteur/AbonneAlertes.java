package tn.smarthealth.capteur;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import java.util.concurrent.CountDownLatch;
import tn.smarthealth.telemetrie.grpc.*;

/**
 * Client d'observation : s'abonne au flux d'alertes (streaming serveur) et les affiche.
 * Alternative en ligne de commande à Postman.
 * Arguments : [graviteMin] (ATTENTION par défaut ou CRITIQUE)
 * Lancement : java -cp app.jar tn.smarthealth.capteur.AbonneAlertes CRITIQUE
 */
public class AbonneAlertes {
    public static void main(String[] args) throws Exception {
        String hote = System.getenv().getOrDefault("GRPC_HOST", "localhost");
        Gravite min = Gravite.valueOf(args.length > 0 ? args[0] : "ATTENTION");
        ManagedChannel canal = ManagedChannelBuilder.forAddress(hote, 9090).usePlaintext().build();
        TelemetrieServiceGrpc.TelemetrieServiceStub stub = TelemetrieServiceGrpc.newStub(canal);
        System.out.println("Abonné aux alertes (gravité minimale : " + min + ")");
        stub.suivreAlertes(FiltreAlertes.newBuilder().setGraviteMin(min).build(),
                new StreamObserver<Alerte>() {
                    @Override public void onNext(Alerte a) {
                        System.out.println("ALERTE REÇUE : " + a.getGravite() + " | patient " + a.getIdPatient()
                                + " | " + a.getMessage() + " | id " + a.getIdAlerte());
                    }
                    @Override public void onError(Throwable t) { System.err.println("Flux interrompu : " + t.getMessage()); }
                    @Override public void onCompleted() { System.out.println("Flux terminé"); }
                });
        new CountDownLatch(1).await();   // le flux reste ouvert
    }
}
