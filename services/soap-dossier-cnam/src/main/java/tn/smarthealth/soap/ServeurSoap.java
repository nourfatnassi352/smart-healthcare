package tn.smarthealth.soap;

import jakarta.xml.ws.Endpoint;

public class ServeurSoap {
    public static void main(String[] args) {
        Endpoint.publish("http://0.0.0.0:8081/dossier", new DossierCnamService());
        System.out.println("Service SOAP prêt : http://localhost:8081/dossier?wsdl");
    }
}
