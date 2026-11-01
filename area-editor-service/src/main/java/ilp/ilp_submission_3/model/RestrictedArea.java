package ilp.ilp_submission_3.model;

import java.time.LocalDateTime;
import java.util.List;

public class RestrictedArea {
    private Integer id;
    private String name;
    private AreaType type;
    private AltitudeLimits limits;
    private List<LngLat> vertices;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public RestrictedArea() {}
    
    public RestrictedArea(Integer id, String name, AreaType type, 
                          AltitudeLimits limits, List<LngLat> vertices) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.limits = limits;
        this.vertices = vertices;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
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
    
    public void setName(String name) {
        this.name = name;
    }
    
    public AreaType getType() {
        return type;
    }
    
    public void setType(AreaType type) {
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
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "RestrictedArea{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", limits=" + limits +
                ", vertices=" + vertices.size() + " points" +
                '}';
    }
}

