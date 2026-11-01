package ilp.ilp_submission_2.service;

import ilp.ilp_submission_2.dto.DeliveryPathResponse;
import ilp.ilp_submission_2.model.LngLat;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeoJsonService {

    public Map<String, Object> convertToGeoJson(DeliveryPathResponse response) {
        Map<String, Object> geoJson = new HashMap<>();
        geoJson.put("type", "LineString");

        List<List<Double>> coordinates = new ArrayList<>();

        if (response.getDronePaths() != null && !response.getDronePaths().isEmpty()) {
            DeliveryPathResponse.DronePath dronePath = response.getDronePaths().get(0);
            if (dronePath.getDeliveries() != null) {
                for (DeliveryPathResponse.Delivery delivery : dronePath.getDeliveries()) {
                    if (delivery.getFlightPath() != null) {
                        for (LngLat position : delivery.getFlightPath()) {
                            List<Double> coord = new ArrayList<>();
                            coord.add(position.getLng());
                            coord.add(position.getLat());
                            coordinates.add(coord);
                        }
                    }
                }
            }
        }
        geoJson.put("coordinates", coordinates);
        return geoJson;
    }
}