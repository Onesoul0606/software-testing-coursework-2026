package ilp.ilp_submission_3.model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum AreaType {
    NO_FLY("no-fly"),
    RESTRICTED("restricted");
    
    private final String value;
    
    AreaType(String value) {
        this.value = value;
    }
    
    @JsonValue
    public String getValue() {
        return value;
    }
    
    public static AreaType fromValue(String value) {
        for (AreaType type : AreaType.values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown area type: " + value);
    }
}

