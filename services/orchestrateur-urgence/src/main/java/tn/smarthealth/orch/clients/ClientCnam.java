package tn.smarthealth.orch.clients;

import jakarta.xml.ws.BindingProvider;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tn.smarthealth.orch.soap.*;      // classes générées par wsimport

@Component
public class ClientCnam {

    private final DossierCnamService port;     // le stub (proxy) généré

    public ClientCnam(@Value("${services.soap.url}") String url) {
        this.port = new DossierCnamService_Service().getDossierCnamServicePort();
        // on remplace l'adresse écrite dans le WSDL par celle de la configuration
        ((BindingProvider) port).getRequestContext()
                .put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, url);
    }

    public ReponseDroits verifierDroits(String idPatient, LettreCle acte) throws Exception {
        return port.verifierDroitsCNAM(idPatient, acte);
    }

    public FeuilleDeSoins emettreFeuille(String idPatient, String idMedecin, List<Acte> actes) throws Exception {
        return port.emettreFeuilleDeSoins(idPatient, idMedecin, actes);
    }

    public List<FeuilleDeSoins> historique(String idPatient) throws Exception {
        return port.consulterHistorique(idPatient);
    }
}
