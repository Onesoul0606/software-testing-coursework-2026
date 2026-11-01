package ilp.ilp_submission_2.integration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import ilp.ilp_submission_2.model.LngLat;
import ilp.ilp_submission_2.model.RestrictedArea.AltitudeLimits;
import java.util.List;

/** Wire DTOs only; no dependency on V3 Java packages. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EditorAreasResponse(Boolean success, Data data, String error) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(List<Area> areas) {}
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Area(Integer id, String name, String type, AltitudeLimits limits,
                       List<LngLat> vertices) {}
}
