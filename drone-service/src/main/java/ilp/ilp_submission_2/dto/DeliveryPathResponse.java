package ilp.ilp_submission_2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import ilp.ilp_submission_2.model.LngLat;
import java.util.List;

/**
 * Response for calcDeliveryPath endpoint.
 * Contains total cost, total moves, and drone paths.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeliveryPathResponse {
    private double totalCost;
    private int totalMoves;
    private List<DronePath> dronePaths;

    public DeliveryPathResponse() {}

    public DeliveryPathResponse(double totalCost, int totalMoves, List<DronePath> dronePaths) {
        this.totalCost = totalCost;
        this.totalMoves = totalMoves;
        this.dronePaths = dronePaths;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public int getTotalMoves() {
        return totalMoves;
    }

    public void setTotalMoves(int totalMoves) {
        this.totalMoves = totalMoves;
    }

    public List<DronePath> getDronePaths() {
        return dronePaths;
    }

    public void setDronePaths(List<DronePath> dronePaths) {
        this.dronePaths = dronePaths;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DronePath {
        private String droneId;
        private List<Delivery> deliveries;

        public DronePath() {}

        public DronePath(String droneId, List<Delivery> deliveries) {
            this.droneId = droneId;
            this.deliveries = deliveries;
        }

        public String getDroneId() {
            return droneId;
        }

        public void setDroneId(String droneId) {
            this.droneId = droneId;
        }

        public List<Delivery> getDeliveries() {
            return deliveries;
        }

        public void setDeliveries(List<Delivery> deliveries) {
            this.deliveries = deliveries;
        }
    }

    /**
     * Represents a single delivery with its flight path.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Delivery {
        private int deliveryId;
        private List<LngLat> flightPath;

        public Delivery() {}

        public Delivery(int deliveryId, List<LngLat> flightPath) {
            this.deliveryId = deliveryId;
            this.flightPath = flightPath;
        }

        public int getDeliveryId() {
            return deliveryId;
        }

        public void setDeliveryId(int deliveryId) {
            this.deliveryId = deliveryId;
        }

        public List<LngLat> getFlightPath() {
            return flightPath;
        }

        public void setFlightPath(List<LngLat> flightPath) {
            this.flightPath = flightPath;
        }
    }
}