package ilp.ilp_submission_2.service;

import ilp.ilp_submission_2.dto.*;
import ilp.ilp_submission_2.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GeometryRegressionTests {
    private final GeometryService geometry = new GeometryService();
    @Test void distanceAndCloseThresholdRetainOriginalUnits() {
        assertEquals(5,geometry.distanceEuclidean(new LngLat(0.0,0.0),new LngLat(3.0,4.0)));
        var request = new IsCloseToRequest();
        request.setPosition1(new LngLat(0.0,0.0));
        request.setPosition2(new LngLat(0.00015,0.0));
        assertFalse(geometry.isClose(request));
        request.setPosition2(new LngLat(0.00014,0.0));
        assertTrue(geometry.isClose(request));
    }
    @Test void nextPositionUsesOriginalStepAndAngleSnapping() {
        var request = new NextPositionRequest();
        request.setStart(new LngLat(0.0,0.0)); request.setAngle(90.0);
        var next = geometry.nextPosition(request);
        assertEquals(0.0,next.getLng(),1e-12); assertEquals(0.00015,next.getLat(),1e-12);
        request.setAngle(1.0);
        assertEquals(0.00015,geometry.nextPosition(request).getLng(),1e-12);
    }
    @Test void polygonIncludesBoundaryAndRejectsOpenPolygon() {
        var region = new Region();
        region.setVertices(List.of(new LngLat(0.0,0.0),new LngLat(1.0,0.0),new LngLat(1.0,1.0),new LngLat(0.0,1.0),new LngLat(0.0,0.0)));
        var request = new IsInRegionRequest(); request.setRegion(region);
        request.setPosition(new LngLat(0.0,0.5)); assertTrue(geometry.isInRegion(request));
        request.setPosition(new LngLat(0.5,0.5)); assertTrue(geometry.isInRegion(request));
        request.setPosition(new LngLat(2.0,2.0)); assertFalse(geometry.isInRegion(request));
        region.setVertices(region.getVertices().subList(0,4));
        assertThrows(IllegalArgumentException.class, () -> geometry.isInRegion(request));
    }
    @Test void rejectsMissingAndNonfiniteCoordinates() {
        var request = new DistanceRequest(); request.setPosition1(new LngLat(Double.NaN,0.0));
        request.setPosition2(new LngLat(0.0,0.0));
        assertThrows(IllegalArgumentException.class, () -> geometry.distance(request));
        request.setPosition1(null);
        assertThrows(IllegalArgumentException.class, () -> geometry.distance(request));
    }
}
