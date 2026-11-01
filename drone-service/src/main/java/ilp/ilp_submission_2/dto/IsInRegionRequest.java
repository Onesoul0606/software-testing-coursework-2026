package ilp.ilp_submission_2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import ilp.ilp_submission_2.model.LngLat;
import ilp.ilp_submission_2.model.Region;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for /isInRegion endpoint.
 * Contains a position and a region definition (with vertices) to test inclusion.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class IsInRegionRequest {

    @NotNull
    private LngLat position;

    @NotNull
    private Region region;

    public LngLat getPosition() {
        return position;
    }

    public void setPosition(LngLat position) {
        this.position = position;
    }

    public Region getRegion() {
        return region;
    }

    public void setRegion(Region region) {
        this.region = region;
    }
}
