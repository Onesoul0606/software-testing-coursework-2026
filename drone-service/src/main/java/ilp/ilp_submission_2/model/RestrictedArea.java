package ilp.ilp_submission_2.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RestrictedArea {
    private Integer id;
    private String name;
    private AltitudeLimits limits;
    private List<LngLat> vertices;

    public RestrictedArea() {}

    public RestrictedArea(Integer id, String name, AltitudeLimits limits, List<LngLat> vertices) {
        this.id = id;
        this.name = name;
        this.limits = limits;
        this.vertices = vertices;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    public AltitudeLimits getLimits() {
        return limits;
    }

    public void setLimits(AltitudeLimits limits) {
        this.limits = limits;
    }

    public List<LngLat> getVertices() {
        return vertices;
    }

    public void setVertices(List<LngLat> vertices) {
        this.vertices = vertices;
    }

    /**
     * Checks if this is a no-fly zone (lower=0, upper=-1).
     *
     * @return true if this is a no-fly zone
     */
    public boolean isNoFlyZone() {
        return limits != null && limits.getLower() != null && limits.getUpper() != null
                && limits.getLower() == 0 && limits.getUpper() == -1;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AltitudeLimits {
        private Integer lower;
        private Integer upper;

        public AltitudeLimits() {}

        public AltitudeLimits(Integer lower, Integer upper) {
            this.lower = lower;
            this.upper = upper;
        }

        public Integer getLower() {
            return lower;
        }

        public void setLower(Integer lower) {
            this.lower = lower;
        }

        public Integer getUpper() {
            return upper;
        }

        public void setUpper(Integer upper) {
            this.upper = upper;
        }
    }
}