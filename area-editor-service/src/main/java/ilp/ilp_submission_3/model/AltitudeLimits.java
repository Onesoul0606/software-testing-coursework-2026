package ilp.ilp_submission_3.model;

// Altitude restrictions for a zone (lower and upper limits in metres)
public class AltitudeLimits {
    private Integer lower;
    private Integer upper;
    
    public AltitudeLimits() {}
    
    public AltitudeLimits(int lower, int upper) {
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
    
    @Override
    public String toString() {
        return "AltitudeLimits{lower=" + lower + ", upper=" + upper + "}";
    }
}

