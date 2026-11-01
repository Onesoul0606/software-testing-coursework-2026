package ilp.ilp_submission_3.dto;

import ilp.ilp_submission_3.model.RestrictedArea;
import java.util.List;

public class ListAreasResponse {
    private List<RestrictedArea> areas;
    private int total;
    
    public ListAreasResponse() {}
    
    public ListAreasResponse(List<RestrictedArea> areas) {
        this.areas = areas;
        this.total = areas.size();
    }
    
    public List<RestrictedArea> getAreas() {
        return areas;
    }
    
    public void setAreas(List<RestrictedArea> areas) {
        this.areas = areas;
    }
    
    public int getTotal() {
        return total;
    }
    
    public void setTotal(int total) {
        this.total = total;
    }
}

