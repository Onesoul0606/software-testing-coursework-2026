package ilp.ilp_submission_3.dto;

import ilp.ilp_submission_3.model.AltitudeLimits;
import ilp.ilp_submission_3.model.LngLat;
import java.util.List;

// Request for updating an existing area (all fields optional)
public class UpdateAreaRequest {
    private String name;
    private String type;
    private AltitudeLimits limits;
    private List<LngLat> vertices;
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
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
}

