package ilp.ilp_submission_3;

import ilp.ilp_submission_3.model.*;
import ilp.ilp_submission_3.service.ValidationService;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ValidationTests {
    private final ValidationService validation = new ValidationService();
    private List<LngLat> triangle() { return List.of(new LngLat(-3.2,55.9),new LngLat(-3.1,55.9),new LngLat(-3.1,56.0)); }
    @Test void closesPolygonExactlyOnceWithoutChangingInput() {
        var input=triangle(); var closed=validation.ensurePolygonClosed(input);
        assertEquals(3,input.size()); assertEquals(4,closed.size()); assertTrue(validation.isPolygonClosed(closed));
        assertEquals(4,validation.ensurePolygonClosed(closed).size());
    }
    @Test void nullMissingAndNonfiniteCoordinatesAreInvalid() {
        assertFalse(validation.isValidCoordinate(null));
        assertFalse(validation.isValidCoordinate(new LngLat()));
        assertFalse(validation.isValidCoordinate(new LngLat(Double.NaN,0)));
        assertFalse(validation.isValidCoordinate(new LngLat(0,Double.POSITIVE_INFINITY)));
        assertFalse(validation.areValidVertices(Arrays.asList(null,null,null)));
    }
    @Test void coordinateBoundariesAreInclusive() {
        assertTrue(validation.isValidCoordinate(new LngLat(-180,-90)));
        assertTrue(validation.isValidCoordinate(new LngLat(180,90)));
        assertFalse(validation.isValidCoordinate(new LngLat(180.01,0)));
        assertFalse(validation.isValidCoordinate(new LngLat(0,90.01)));
    }
    @Test void rejectsDegenerateRepeatedAndSelfIntersectingPolygons() {
        assertFalse(validation.areValidVertices(List.of(new LngLat(0,0),new LngLat(1,1),new LngLat(2,2))));
        assertFalse(validation.areValidVertices(List.of(new LngLat(0,0),new LngLat(1,0),new LngLat(0,0))));
        assertFalse(validation.areValidVertices(List.of(new LngLat(0,0),new LngLat(2,2),new LngLat(0,2),new LngLat(2,0))));
        assertFalse(validation.areValidVertices(null));
    }
    @Test void rejectsNegativeOrReversedBoundedAltitudeLimits() {
        assertThrows(IllegalArgumentException.class, () -> validation.validateArea("x","restricted",new AltitudeLimits(-1,20),triangle()));
        assertThrows(IllegalArgumentException.class, () -> validation.validateArea("x","restricted",new AltitudeLimits(20,20),triangle()));
        assertThrows(IllegalArgumentException.class, () -> validation.validateArea("x","restricted",new AltitudeLimits(30,20),triangle()));
        assertDoesNotThrow(() -> validation.validateArea("x","restricted",new AltitudeLimits(0,20),triangle()));
    }
}
