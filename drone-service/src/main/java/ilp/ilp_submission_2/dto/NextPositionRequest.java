package ilp.ilp_submission_2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import ilp.ilp_submission_2.model.LngLat;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for /nextPosition endpoint.
 * Contains a start coordinate and an angle to compute the next position.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class NextPositionRequest {

    @NotNull
    private LngLat start;

    @NotNull
    private Double angle;

    public LngLat getStart() {
        return start;
    }

    public void setStart(LngLat start) {
        this.start = start;
    }

    public Double getAngle() {
        return angle;
    }

    public void setAngle(Double angle) {
        this.angle = angle;
    }
}
