package ilp.ilp_submission_2.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import ilp.ilp_submission_2.client.IlpRestClient;
import ilp.ilp_submission_2.dto.DeliveryPathResponse;
import ilp.ilp_submission_2.dto.IsInRegionRequest;
import ilp.ilp_submission_2.dto.MedDispatchRec;
import ilp.ilp_submission_2.integration.AreaNormalizer;
import ilp.ilp_submission_2.integration.RestrictedAreaProvider;
import ilp.ilp_submission_2.model.Drone;
import ilp.ilp_submission_2.model.DroneForServicePoint;
import ilp.ilp_submission_2.model.LngLat;
import ilp.ilp_submission_2.model.RestrictedArea;
import ilp.ilp_submission_2.model.ServicePoint;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

/**
 * Route scenario "safe outward leg followed by a failed return" (added 22 November 2026).
 *
 * The delivery point sits inside a cup of thin no-fly walls with one slit. A waypoint outside the cup can see the
 * delivery point through the slit, so the outward leg can finish. From the delivery point every one of the sixteen
 * legal moves is 0.00015 long, longer than the cup, and the slit lies between the 90 and 112.5 degree directions,
 * so no first move of the return leg is clear.
 */
class FailedReturnTests {
    private static final double MOVE = 0.00015;
    private static final double INNER = 0.000025, OUTER = 0.00005;
    /** Reachable in six moves: one at 67.5 degrees, then five due east, passing above the cup. */
    private static final double APPROACH_LNG = 5 * MOVE + MOVE * Math.cos(Math.toRadians(67.5));
    private static final double APPROACH_LAT = MOVE * Math.sin(Math.toRadians(67.5));
    /** The delivery point is 0.0001 from that waypoint, which lies at 100 degrees as seen from the delivery point. */
    private static final double TARGET_LNG = APPROACH_LNG - 0.0001 * Math.cos(Math.toRadians(100));
    private static final double TARGET_LAT = APPROACH_LAT - 0.0001 * Math.sin(Math.toRadians(100));

    private final ObjectMapper json = new ObjectMapper();
    private final IlpRestClient ilp = mock(IlpRestClient.class);
    private final RestrictedAreaProvider areas = mock(RestrictedAreaProvider.class);
    private final GeometryService geometry = spy(new GeometryService());
    private final List<double[]> probes = new ArrayList<>();
    private final PathPlanningService planner = new PathPlanningService(ilp, geometry, areas);

    private MedDispatchRec fixture() {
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
        doAnswer(invocation -> {
            IsInRegionRequest query = invocation.getArgument(0);
            probes.add(new double[]{query.getPosition().getLng(), query.getPosition().getLat()});
            return invocation.callRealMethod();
        }).when(geometry).isInRegion(any(IsInRegionRequest.class));
        var dispatch = new MedDispatchRec(); dispatch.setId(1);
        dispatch.setDelivery(new LngLat(TARGET_LNG, TARGET_LAT));
        dispatch.setRequirements(new MedDispatchRec.Requirements(1.0, false, false, null));
        return dispatch;
    }

    private static RestrictedArea wall(int id, double left, double bottom, double right, double top) {
        return AreaNormalizer.normalize(new RestrictedArea(id, "wall-" + id, new RestrictedArea.AltitudeLimits(0, -1),
                List.of(new LngLat(TARGET_LNG + left, TARGET_LAT + bottom), new LngLat(TARGET_LNG + right, TARGET_LAT + bottom),
                        new LngLat(TARGET_LNG + right, TARGET_LAT + top), new LngLat(TARGET_LNG + left, TARGET_LAT + top))));
    }

    /** Offsets are relative to the delivery point; the slit in the top wall spans slitLeft to slitRight. */
    static double[][] cupOffsets(double slitLeft, double slitRight) {
        return new double[][]{{-OUTER, -OUTER, -INNER, OUTER}, {INNER, -OUTER, OUTER, OUTER},
                {-INNER, -OUTER, INNER, -INNER}, {-INNER, INNER, slitLeft, OUTER}, {slitRight, INNER, INNER, OUTER}};
    }

    private List<RestrictedArea> cup(double slitLeft, double slitRight) {
        List<RestrictedArea> walls = new ArrayList<>();
        double[][] offsets = cupOffsets(slitLeft, slitRight);
        for (int i = 0; i < offsets.length; i++)
            walls.add(wall(30 + i, offsets[i][0], offsets[i][1], offsets[i][2], offsets[i][3]));
        return walls;
    }

    private boolean probed(double lng, double lat) {
        return probes.stream().anyMatch(p -> Math.abs(p[0] - lng) < 1e-12 && Math.abs(p[1] - lat) < 1e-12);
    }

    private void retain(String name, DeliveryPathResponse response, List<RestrictedArea> walls, Map<String, Object> extra)
            throws Exception {
        String destination = System.getProperty("st.technique.evidence.dir");
        if (destination == null) return;
        Path folder = Path.of(destination);
        Files.createDirectories(folder);
        var record = new LinkedHashMap<String, Object>();
        record.put("delivery_point", Map.of("lng", TARGET_LNG, "lat", TARGET_LAT));
        record.put("approach_waypoint", Map.of("lng", APPROACH_LNG, "lat", APPROACH_LAT));
        record.put("walls", json.valueToTree(walls));
        record.put("membership_probes", probes.size());
        record.putAll(extra);
        record.put("response", json.valueToTree(response));
        Files.writeString(folder.resolve("planner-" + name + ".json"),
                json.writerWithDefaultPrettyPrinter().writeValueAsString(record) + "\n");
    }

    @Test void outwardLegThroughTheSlitFollowedByBlockedReturnWithholdsTheWholeTrip() throws Exception {
        var dispatch = fixture();
        var walls = cup(-0.000018, -0.000002);
        when(areas.getRestrictedAreas()).thenReturn(walls);

        DeliveryPathResponse result = planner.planDeliveryPath(List.of(dispatch));

        assertEquals(1, result.getDronePaths().size());
        var deliveries = result.getDronePaths().getFirst().getDeliveries();
        assertEquals(1, deliveries.size());
        assertEquals(1, deliveries.getFirst().getDeliveryId(), "the delivery identifier is preserved");
        assertTrue(deliveries.getFirst().getFlightPath().isEmpty(), "no path is returned without a complete return leg");
        assertEquals(0, result.getTotalMoves());
        assertEquals(0.0, result.getTotalCost());

        // Witness that the return search ran: all sixteen one-move neighbours of the delivery point were queried.
        // The return leg is only searched after a nonempty outward path exists.
        int neighboursQueried = 0;
        for (int k = 0; k < 16; k++) {
            double angle = Math.toRadians(22.5 * k);
            if (probed(TARGET_LNG + MOVE * Math.cos(angle), TARGET_LAT + MOVE * Math.sin(angle))) neighboursQueried++;
        }
        assertEquals(16, neighboursQueried, "the return search started from the delivery point");
        retain("outwardLegThroughTheSlitFollowedByBlockedReturnWithholdsTheWholeTrip", result, walls,
                Map.of("return_neighbours_queried", neighboursQueried));
    }

    @Test void sameCupWithASlitThatIncludesTheNorthDirectionAllowsTheRoundTrip() throws Exception {
        var dispatch = fixture();
        var walls = cup(-0.000018, 0.000005);   // the 90 degree move from the delivery point is now clear
        when(areas.getRestrictedAreas()).thenReturn(walls);

        DeliveryPathResponse result = planner.planDeliveryPath(List.of(dispatch));

        List<LngLat> path = result.getDronePaths().getFirst().getDeliveries().getFirst().getFlightPath();
        assertFalse(path.isEmpty(), "control: the cup itself does not prevent a round trip");
        assertTrue(path.stream().anyMatch(p -> p.getLng() == TARGET_LNG && p.getLat() == TARGET_LAT));
        assertEquals(0.0, path.getLast().getLng());
        assertEquals(0.0, path.getLast().getLat());
        assertEquals(path.size() - 1, result.getTotalMoves());
        retain("sameCupWithASlitThatIncludesTheNorthDirectionAllowsTheRoundTrip", result, walls, Map.of());
    }
}
