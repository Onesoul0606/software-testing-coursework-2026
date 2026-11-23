package ilp.ilp_submission_2.service;

import ilp.ilp_submission_2.client.IlpRestClient;
import ilp.ilp_submission_2.dto.DeliveryPathResponse;
import ilp.ilp_submission_2.dto.MedDispatchRec;
import ilp.ilp_submission_2.integration.AreaNormalizer;
import ilp.ilp_submission_2.integration.RestrictedAreaProvider;
import ilp.ilp_submission_2.model.Drone;
import ilp.ilp_submission_2.model.DroneForServicePoint;
import ilp.ilp_submission_2.model.LngLat;
import ilp.ilp_submission_2.model.RestrictedArea;
import ilp.ilp_submission_2.model.ServicePoint;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Tests written from the LO5.1 review findings (added 22 November 2026); see docs/coursework/LO5.md (Applied review). */
class ReviewFindingTests {
    private final IlpRestClient ilp = mock(IlpRestClient.class);
    private final RestrictedAreaProvider areas = mock(RestrictedAreaProvider.class);
    private final PathPlanningService planner = new PathPlanningService(ilp, new GeometryService(), areas);

    private MedDispatchRec dispatchFrom(double depotLng, double depotLat, double targetLng, double targetLat) {
        var capability = new Drone.DroneCapability();
        capability.setCapacity(10.0); capability.setCooling(true); capability.setHeating(true);
        capability.setMaxMoves(1000); capability.setCostPerMove(1.0);
        capability.setCostInitial(2.0); capability.setCostFinal(3.0);
        when(ilp.getDrones()).thenReturn(List.of(new Drone("d1", "fixture", capability)));
        var depot = new ServicePoint(); depot.setId(1);
        var location = new ServicePoint.Location(); location.setLng(depotLng); location.setLat(depotLat);
        depot.setLocation(location);
        when(ilp.getServicePoints()).thenReturn(List.of(depot));
        when(ilp.getDronesForServicePoints()).thenReturn(List.of(new DroneForServicePoint(1,
                List.of(new DroneForServicePoint.DroneAvailability("d1", List.of())))));
        var dispatch = new MedDispatchRec(); dispatch.setId(1);
        dispatch.setDelivery(new LngLat(targetLng, targetLat));
        dispatch.setRequirements(new MedDispatchRec.Requirements(1.0, false, false, null));
        return dispatch;
    }

    private static RestrictedArea noFlyRectangle(double left, double bottom, double right, double top) {
        return AreaNormalizer.normalize(new RestrictedArea(1, "zone", new RestrictedArea.AltitudeLimits(0, -1),
                List.of(new LngLat(left, bottom), new LngLat(right, bottom),
                        new LngLat(right, top), new LngLat(left, top))));
    }

    /**
     * F5: the first move east of a depot at longitude 179.99995 would be at 180.0001, outside the valid range.
     * The delivery lies to the west and the only no-fly zone is a degree away, so a legal route exists.
     */
    @Test void validRouteBesideTheAntimeridianIsPlannedWithoutLeavingTheCoordinateRange() {
        var dispatch = dispatchFrom(179.99995, 0.0, 179.99905, 0.0);
        when(areas.getRestrictedAreas()).thenReturn(List.of(noFlyRectangle(179.0, 1.0, 179.001, 1.001)));

        DeliveryPathResponse result = planner.planDeliveryPath(List.of(dispatch));

        List<LngLat> path = result.getDronePaths().getFirst().getDeliveries().getFirst().getFlightPath();
        assertFalse(path.isEmpty(), "a legal westward route exists");
        assertTrue(path.stream().allMatch(p -> p.getLng() >= -180.0 && p.getLng() <= 180.0
                && p.getLat() >= -90.0 && p.getLat() <= 90.0), "every waypoint is a valid coordinate");
        assertTrue(path.stream().anyMatch(p -> p.getLng() == 179.99905 && p.getLat() == 0.0), "the delivery point is visited");
        assertEquals(179.99995, path.getLast().getLng());
        assertEquals(0.0, path.getLast().getLat());
        assertEquals(path.size() - 1, result.getTotalMoves());
    }

    /** Control for F5: the same geometry one degree further west already works, so the fixture itself is sound. */
    @Test void sameRouteAwayFromTheAntimeridianIsPlanned() {
        var dispatch = dispatchFrom(178.99995, 0.0, 178.99905, 0.0);
        when(areas.getRestrictedAreas()).thenReturn(List.of(noFlyRectangle(178.0, 1.0, 178.001, 1.001)));

        List<LngLat> path = planner.planDeliveryPath(List.of(dispatch))
                .getDronePaths().getFirst().getDeliveries().getFirst().getFlightPath();

        assertFalse(path.isEmpty());
        assertEquals(178.99995, path.getLast().getLng());
    }
}
