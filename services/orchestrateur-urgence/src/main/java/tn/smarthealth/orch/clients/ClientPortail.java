package tn.smarthealth.orch.clients;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ClientPortail {

    private final RestClient http;

    public ClientPortail(@Value("${services.rest.url}") String url) {
        this.http = RestClient.builder().baseUrl(url).build();
    }

    /** POST /api/ambulances (contrat 0.4 point 1) */
    public Map<?, ?> demanderAmbulance(String idPatient, String motif) {
        return http.post().uri("/api/ambulances")
                .body(Map.of("idPatient", idPatient, "motif", motif))
                .retrieve()
                .body(Map.class);
    }

    /** POST /api/rendez-vous/urgence (contrat 0.4 point 2) */
    public Map<?, ?> rdvUrgence(String idPatient, String motif) {
        return http.post().uri("/api/rendez-vous/urgence")
                .body(Map.of("idPatient", idPatient, "motif", motif))
                .retrieve()
                .body(Map.class);
    }
}
