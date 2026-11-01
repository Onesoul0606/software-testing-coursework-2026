package ilp.ilp_submission_2.client;

import ilp.ilp_submission_2.model.Drone;
import ilp.ilp_submission_2.model.DroneForServicePoint;
import ilp.ilp_submission_2.model.RestrictedArea;
import ilp.ilp_submission_2.model.ServicePoint;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class IlpRestClient {

    private final String ilpEndpoint;
    private final RestTemplate restTemplate;

    public IlpRestClient(String ilpEndpoint, RestTemplate restTemplate) {
        this.ilpEndpoint = ilpEndpoint;
        this.restTemplate = restTemplate;
    }

        public List<Drone> getDrones() {
        String url = ilpEndpoint + "drones";
        ResponseEntity<List<Drone>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        return response.getBody();
    }

        public List<ServicePoint> getServicePoints() {
        String url = ilpEndpoint + "service-points";
        ResponseEntity<List<ServicePoint>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        return response.getBody();
    }

        public List<RestrictedArea> getRestrictedAreas() {
        String url = ilpEndpoint + "restricted-areas";
        ResponseEntity<List<RestrictedArea>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        return response.getBody();
    }

        public List<DroneForServicePoint> getDronesForServicePoints() {
        String url = ilpEndpoint + "drones-for-service-points";
        ResponseEntity<List<DroneForServicePoint>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        return response.getBody();
    }
}