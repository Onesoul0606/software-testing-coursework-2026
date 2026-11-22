package ilp.ilp_submission_2.service;

import ilp.ilp_submission_2.client.IlpRestClient;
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

/**
 * R3: a route that lies wholly inside one no-fly zone crosses none of its edges (added 22 November 2026).
 * Mutation testing showed that the earlier blocked-start and blocked-target tests would still pass if the
 * point-in-zone check were removed, because in those cases the edge-crossing check alone blocks the route.
 */
class EnclosingZoneTests {
    @Test void depotAndDeliveryInsideTheSameNoFlyZoneAreWithheld() {
        var ilp = mock(IlpRestClient.class);
        var areas = mock(RestrictedAreaProvider.class);
        var capability = new Drone.DroneCapability();
        capability.setCapacity(10.0); capability.setCooling(true); capability.setHeating(true);
        capability.setMaxMoves(1000); capability.setCostPerMove(1.0);
        capability.setCostInitial(2.0); capability.setCostFinal(3.0);
        when(ilp.getDrones()).thenReturn(List.of(new Drone("d1", "fixture", capability)));
        var depot = new ServicePoint(); depot.setId(1);
        var location = new ServicePoint.Location(); location.setLng(0.0); location.setLat(0.0);
        depot.setLocation(location);
        when(ilp.getServicePoints()).thenReturn(List.of(depot));
        when(ilp.getDronesForServicePoints()).thenReturn(List.of(new DroneForServicePoint(1,
                List.of(new DroneForServicePoint.DroneAvailability("d1", List.of())))));
        var dispatch = new MedDispatchRec(); dispatch.setId(1);
        dispatch.setDelivery(new LngLat(0.0009, 0.0));
        dispatch.setRequirements(new MedDispatchRec.Requirements(1.0, false, false, null));
        // The zone contains the depot, the delivery point and every point of the direct line between them.
        RestrictedArea zone = AreaNormalizer.normalize(new RestrictedArea(1, "enclosing zone",
                new RestrictedArea.AltitudeLimits(0, -1), List.of(new LngLat(-0.001, -0.001), new LngLat(0.002, -0.001),
                new LngLat(0.002, 0.001), new LngLat(-0.001, 0.001))));
        when(areas.getRestrictedAreas()).thenReturn(List.of(zone));

        var result = new PathPlanningService(ilp, new GeometryService(), areas).planDeliveryPath(List.of(dispatch));

        var deliveries = result.getDronePaths().getFirst().getDeliveries();
        assertEquals(1, deliveries.getFirst().getDeliveryId());
        assertTrue(deliveries.getFirst().getFlightPath().isEmpty(), "no path may be returned inside a no-fly zone");
        assertEquals(0, result.getTotalMoves());
    }
}
