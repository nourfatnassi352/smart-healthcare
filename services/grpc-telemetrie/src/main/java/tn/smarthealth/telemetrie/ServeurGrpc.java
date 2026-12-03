package tn.smarthealth.telemetrie;

import io.grpc.Server;
import io.grpc.ServerBuilder;

public class ServeurGrpc {
    public static void main(String[] args) throws Exception {
        Server serveur = ServerBuilder.forPort(9090)
                .addService(new TelemetrieServiceImpl())
                .build()
                .start();
        System.out.println("Service gRPC télémétrie démarré sur le port 9090");
        Runtime.getRuntime().addShutdownHook(new Thread(serveur::shutdown));
        serveur.awaitTermination();
    }
}
