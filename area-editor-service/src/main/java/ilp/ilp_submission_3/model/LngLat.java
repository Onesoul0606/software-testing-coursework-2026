package ilp.ilp_submission_3.model;

public class LngLat {
    private Double lng;
    private Double lat;
    
    public LngLat() {}
    
    public LngLat(double lng, double lat) {
        this.lng = lng;
        this.lat = lat;
    }
    
    public Double getLng() {
        return lng;
    }
    
    public void setLng(Double lng) {
        this.lng = lng;
    }
    
    public Double getLat() {
        return lat;
    }
    
    public void setLat(Double lat) {
        this.lat = lat;
    }
    
    @Override
    public String toString() {
        return "LngLat{lng=" + lng + ", lat=" + lat + "}";
    }
}

