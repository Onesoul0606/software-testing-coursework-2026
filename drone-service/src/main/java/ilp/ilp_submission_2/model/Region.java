package ilp.ilp_submission_2.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Represents a polygonal region defined by a name and a list of vertices.
 * The region must be closed (first and last vertex are identical).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Region {

    @NotNull
    private String name;

    @NotNull
    private List<LngLat> vertices;

    public Region() {}

    public Region(String name, List<LngLat> vertices) {
        this.name = name;
        this.vertices = vertices;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<LngLat> getVertices() {
        return vertices;
    }

    public void setVertices(List<LngLat> vertices) {
        this.vertices = vertices;
    }
}
