package ilp.ilp_submission_2.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DroneForServicePoint {
    private Integer servicePointId;
    private List<DroneAvailability> drones;

    public DroneForServicePoint() {}

    public DroneForServicePoint(Integer servicePointId, List<DroneAvailability> drones) {
        this.servicePointId = servicePointId;
        this.drones = drones;
    }

    public Integer getServicePointId() {
        return servicePointId;
    }

    public void setServicePointId(Integer servicePointId) {
        this.servicePointId = servicePointId;
    }

    public List<DroneAvailability> getDrones() {
        return drones;
    }

    public void setDrones(List<DroneAvailability> drones) {
        this.drones = drones;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DroneAvailability {
        private String id;
        private List<Availability> availability;

        public DroneAvailability() {}

        public DroneAvailability(String id, List<Availability> availability) {
            this.id = id;
            this.availability = availability;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public List<Availability> getAvailability() {
            return availability;
        }

        public void setAvailability(List<Availability> availability) {
            this.availability = availability;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Availability {
        private DayOfWeek dayOfWeek;
        private LocalTime from;
        private LocalTime until;

        public Availability() {}

        public Availability(DayOfWeek dayOfWeek, LocalTime from, LocalTime until) {
            this.dayOfWeek = dayOfWeek;
            this.from = from;
            this.until = until;
        }

        public DayOfWeek getDayOfWeek() {
            return dayOfWeek;
        }

        public void setDayOfWeek(DayOfWeek dayOfWeek) {
            this.dayOfWeek = dayOfWeek;
        }

        public LocalTime getFrom() {
            return from;
        }

        public void setFrom(LocalTime from) {
            this.from = from;
        }

        public LocalTime getUntil() {
            return until;
        }

        public void setUntil(LocalTime until) {
            this.until = until;
        }
    }
}