package ilp.ilp_submission_2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import ilp.ilp_submission_2.model.LngLat;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for /isCloseTo endpoint.
 * Contains two positions to check if they are within the threshold distance.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class IsCloseToRequest {

    @NotNull
    private LngLat position1;

    @NotNull
    private LngLat position2;

    public LngLat getPosition1() {
        return position1;
    }

    public void setPosition1(LngLat position1) {
        this.position1 = position1;
    }

    public LngLat getPosition2() {
        return position2;
    }

    public void setPosition2(LngLat position2) {
        this.position2 = position2;
    }
}
