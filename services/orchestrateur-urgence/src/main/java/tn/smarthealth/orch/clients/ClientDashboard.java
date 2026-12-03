package tn.smarthealth.orch.clients;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ClientDashboard {

    private static final String MUTATION = """
        mutation Creer($input: FicheInput!) {
          creerFicheIntervention(input: $input) { id creeLe }
        }""";

    private final RestClient http;

    public ClientDashboard(@Value("${services.graphql.url}") String url) {
        this.http = RestClient.builder().baseUrl(url).build();
    }

    public Map<?, ?> creerFiche(Map<String, Object> input) {
        Map<?, ?> reponse = http.post().uri("")
                .body(Map.of("query", MUTATION, "variables", Map.of("input", input)))
                .retrieve()
                .body(Map.class);
        // GraphQL répond 200 même en cas d'erreur : on vérifie le champ "errors"
        if (reponse != null && reponse.get("errors") != null) {
            throw new IllegalStateException("Erreur GraphQL : " + reponse.get("errors"));
        }
        return reponse;
    }
}
