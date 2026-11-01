package ilp.ilp_submission_2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import ilp.ilp_submission_2.model.LngLat;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Request body representing a medicine dispatch record.
 * Query and planning endpoints validate different subsets of these fields.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class MedDispatchRec {

    @NotNull
    private Integer id;
    private LocalDate date;
    private LocalTime time;
    private LngLat delivery;

    @NotNull
    private Requirements requirements;

    public MedDispatchRec() {}

    public MedDispatchRec(Integer id, LocalDate date, LocalTime time, Requirements requirements) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.requirements = requirements;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public Requirements getRequirements() {
        return requirements;
    }

    public void setRequirements(Requirements requirements) {
        this.requirements = requirements;
    }

    public LngLat getDelivery() {
        return delivery;
    }

    public void setDelivery(LngLat delivery) {
        this.delivery = delivery;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Requirements {

        @NotNull
        private Double capacity;
        private Boolean cooling;
        private Boolean heating;
        private Double maxCost;

        public Requirements() {}
        
        /**
         * Validates that cooling and heating are not both true, either or constraint.
         * 
         * @throws IllegalArgumentException if both cooling and heating are true
         */
        public void validate() {
            if (getCooling() && getHeating()) {
                throw new IllegalArgumentException("Cooling and heating cannot both be true");
            }
        }

        public Requirements(Double capacity, Boolean cooling, Boolean heating, Double maxCost) {
            this.capacity = capacity;
            this.cooling = cooling;
            this.heating = heating;
            this.maxCost = maxCost;
        }

        public Double getCapacity() {
            return capacity;
        }

        public void setCapacity(Double capacity) {
            this.capacity = capacity;
        }

        public Boolean getCooling() {
            return cooling != null ? cooling : false;
        }

        public void setCooling(Boolean cooling) {
            this.cooling = cooling;
        }

        public Boolean getHeating() {
            return heating != null ? heating : false;
        }

        public void setHeating(Boolean heating) {
            this.heating = heating;
        }

        /**
         * Checks if cooling requirement is explicitly specified (not null).
         * 
         * @return true if cooling requirement is present, false otherwise
         */
        public boolean hasCoolingRequirement() {
            return cooling != null;
        }

        /**
         * Checks if heating requirement is explicitly specified (not null).
         * 
         * @return true if heating requirement is present, false otherwise
         */
        public boolean hasHeatingRequirement() {
            return heating != null;
        }

        public Double getMaxCost() {
            return maxCost;
        }

        public void setMaxCost(Double maxCost) {
            this.maxCost = maxCost;
        }
    }
}