package ilp.ilp_submission_2.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({"name", "id", "capability"})
public class Drone {
    private String id;
    private String name;
    private DroneCapability capability;

    public Drone() {}

    public Drone(String id, String name, DroneCapability capability) {
        this.id = id;
        this.name = name;
        this.capability = capability;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DroneCapability getCapability() {
        return capability;
    }

    public void setCapability(DroneCapability capability) {
        this.capability = capability;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonPropertyOrder({"cooling", "heating", "capacity", "maxMoves", "costPerMove", "costInitial", "costFinal"})
    public static class DroneCapability {
        private Boolean cooling;
        private Boolean heating;
        private Double capacity;
        private Integer maxMoves;
        private Double costPerMove;
        private Double costInitial;
        private Double costFinal;

        public DroneCapability() {}

        public Boolean getCooling() {
            return cooling;
        }

        public void setCooling(Boolean cooling) {
            this.cooling = cooling;
        }

        public Boolean getHeating() {
            return heating;
        }

        public void setHeating(Boolean heating) {
            this.heating = heating;
        }

        public Double getCapacity() {
            return capacity;
        }

        public void setCapacity(Double capacity) {
            this.capacity = capacity;
        }

        public Integer getMaxMoves() {
            return maxMoves;
        }

        public void setMaxMoves(Integer maxMoves) {
            this.maxMoves = maxMoves;
        }

        public Double getCostPerMove() {
            return costPerMove;
        }

        public void setCostPerMove(Double costPerMove) {
            this.costPerMove = costPerMove;
        }

        public Double getCostInitial() {
            return costInitial;
        }

        public void setCostInitial(Double costInitial) {
            this.costInitial = costInitial;
        }

        public Double getCostFinal() {
            return costFinal;
        }

        public void setCostFinal(Double costFinal) {
            this.costFinal = costFinal;
        }
    }
}