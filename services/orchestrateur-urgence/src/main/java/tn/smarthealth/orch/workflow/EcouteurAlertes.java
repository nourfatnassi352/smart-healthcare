package tn.smarthealth.orch.workflow;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tn.smarthealth.telemetrie.grpc.Alerte;
import tn.smarthealth.telemetrie.grpc.FiltreAlertes;
import tn.smarthealth.telemetrie.grpc.Gravite;
import tn.smarthealth.telemetrie.grpc.TelemetrieServiceGrpc;

@Component
public class EcouteurAlertes {

    private final WorkflowUrgenceService workflow;
    private final TelemetrieServiceGrpc.TelemetrieServiceStub stub;
    private final ScheduledExecutorService planificateur = Executors.newSingleThreadScheduledExecutor();
    private final ExecutorService travailleurs = Executors.newFixedThreadPool(4);

    public EcouteurAlertes(WorkflowUrgenceService workflow,
                           @Value("${services.grpc.host}") String hote,
                           @Value("${services.grpc.port}") int port) {
        this.workflow = workflow;
        ManagedChannel canal = ManagedChannelBuilder.forAddress(hote, port).usePlaintext().build();
        this.stub = TelemetrieServiceGrpc.newStub(canal);   // stub ASYNCHRONE
    }

    @EventListener(ApplicationReadyEvent.class)
    public void sAbonner() {
        FiltreAlertes filtre = FiltreAlertes.newBuilder().setGraviteMin(Gravite.ATTENTION).build();
        stub.suivreAlertes(filtre, new StreamObserver<>() {
            @Override public void onNext(Alerte a) {
                // le workflow s'exécute dans un autre fil pour ne pas bloquer la réception
                travailleurs.submit(() -> workflow.executer(a));
            }
            @Override public void onError(Throwable t) {
                System.out.println("gRPC indisponible (" + t.getMessage() + "), nouvel essai dans 5 s");
                reessayer();
            }
            @Override public void onCompleted() { reessayer(); }
        });
        System.out.println("Abonné au flux d'alertes gRPC");
    }

    private void reessayer() { planificateur.schedule(this::sAbonner, 5, TimeUnit.SECONDS); }
}
