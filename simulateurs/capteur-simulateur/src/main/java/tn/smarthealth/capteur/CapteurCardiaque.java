package tn.smarthealth.capteur;

import com.google.protobuf.Timestamp;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import java.time.Instant;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import tn.smarthealth.telemetrie.grpc.*;

/**
 * Capteur cardiaque virtuel.
 * Arguments : [idPatient] [mode]    mode = critique (défaut) ou attention
 * Exemple : java -jar app.jar PAT-0002 critique
 */
public class CapteurCardiaque {
    public static void main(String[] args) throws Exception {
        String hote = System.getenv().getOrDefault("GRPC_HOST", "localhost");
        String patient = args.length > 0 ? args[0] : "PAT-0002";
        String mode = args.length > 1 ? args[1] : "critique";

        ManagedChannel canal = ManagedChannelBuilder.forAddress(hote, 9090).usePlaintext().build();
        TelemetrieServiceGrpc.TelemetrieServiceStub stub = TelemetrieServiceGrpc.newStub(canal);
        CountDownLatch fin = new CountDownLatch(1);

        // L'observateur qui recevra la réponse unique du serveur (le résumé)
        StreamObserver<Mesure> envoi = stub.envoyerMesures(new StreamObserver<>() {
            @Override public void onNext(ResumeEnvoi r) {
                System.out.println("Résumé du serveur : " + r.getMesuresRecues()
                        + " mesures reçues, " + r.getAlertesDeclenchees() + " alerte(s)");
            }
            @Override public void onError(Throwable t) { System.err.println("Erreur : " + t.getMessage()); fin.countDown(); }
            @Override public void onCompleted() { fin.countDown(); }
        });

        Random rnd = new Random();
        for (int i = 0; i < 40; i++) {
            double bpm;
            if (i < 30) bpm = 70 + rnd.nextInt(20);                          // normal : 70-89
            else if (mode.equals("attention")) bpm = 125 + rnd.nextInt(15);  // 125-139 -> ATTENTION
            else bpm = 160 + rnd.nextInt(20);                                // 160-179 -> CRITIQUE

            Instant now = Instant.now();
            envoi.onNext(Mesure.newBuilder()
                    .setIdPatient(patient)
                    .setIdCapteur("ECG-01")
                    .setType(TypeMesure.FREQUENCE_CARDIAQUE)
                    .setValeur(bpm)
                    .setHorodatage(Timestamp.newBuilder()
                            .setSeconds(now.getEpochSecond()).setNanos(now.getNano()))
                    .build());
            System.out.println("Envoyé (" + patient + ") : " + bpm + " bpm");
            Thread.sleep(500);
        }
        envoi.onCompleted();      // fin du flux client
        fin.await();
        canal.shutdown();
    }
}
