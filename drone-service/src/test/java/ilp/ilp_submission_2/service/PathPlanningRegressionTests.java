package ilp.ilp_submission_2.service;

import ilp.ilp_submission_2.client.IlpRestClient;
import ilp.ilp_submission_2.dto.*;
import ilp.ilp_submission_2.model.*;
import ilp.ilp_submission_2.integration.*;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PathPlanningRegressionTests {
    private final IlpRestClient ilp = mock(IlpRestClient.class);
    private final RestrictedAreaProvider areas = mock(RestrictedAreaProvider.class);
    private final PathPlanningService planner = new PathPlanningService(ilp,new GeometryService(),areas);
    private MedDispatchRec dispatch;
    @BeforeEach void fixture() {
        var cap = new Drone.DroneCapability(); cap.setCapacity(10.0); cap.setCooling(true); cap.setHeating(true);
        cap.setMaxMoves(1000); cap.setCostPerMove(1.0); cap.setCostInitial(2.0); cap.setCostFinal(3.0);
        when(ilp.getDrones()).thenReturn(List.of(new Drone("d1","fixture",cap)));
        var sp = new ServicePoint(); sp.setId(1); var location = new ServicePoint.Location();
        location.setLng(0.0); location.setLat(0.0); sp.setLocation(location);
        when(ilp.getServicePoints()).thenReturn(List.of(sp));
        when(ilp.getDronesForServicePoints()).thenReturn(List.of(new DroneForServicePoint(1,List.of(new DroneForServicePoint.DroneAvailability("d1",List.of())))));
        when(areas.getRestrictedAreas()).thenReturn(List.of());
        dispatch = new MedDispatchRec(); dispatch.setId(1); dispatch.setDelivery(new LngLat(0.0009,0.0));
        dispatch.setRequirements(new MedDispatchRec.Requirements(1.0,false,false,null));
    }
    static RestrictedArea rectangle(double left, double bottom, double right, double top, int lower, int upper) {
        return AreaNormalizer.normalize(new RestrictedArea(1,"zone",new RestrictedArea.AltitudeLimits(lower,upper),List.of(
            new LngLat(left,bottom),new LngLat(right,bottom),new LngLat(right,top),new LngLat(left,top))));
    }
    private List<LngLat> flight(DeliveryPathResponse response) { return response.getDronePaths().getFirst().getDeliveries().getFirst().getFlightPath(); }
    @Test void unobstructedDeliveryReturnsHomeAndAccountsForCost() {
        var result = planner.planDeliveryPath(List.of(dispatch)); var path = flight(result);
        assertTrue(path.size() > 5); assertEquals(0.0,path.getLast().getLng()); assertEquals(0.0,path.getLast().getLat());
        assertEquals(path.size()-1,result.getTotalMoves()); assertEquals(5.0+result.getTotalMoves(),result.getTotalCost());
        verify(areas).getRestrictedAreas(); verify(ilp,never()).getRestrictedAreas();
    }
    @Test void targetInsideNoFlyZonePreventsDeliveryAndReturnPath() {
        when(areas.getRestrictedAreas()).thenReturn(List.of(rectangle(0.0008,-0.0001,0.001,0.0001,0,-1)));
        var result = planner.planDeliveryPath(List.of(dispatch));
        assertTrue(flight(result).isEmpty()); assertEquals(0,result.getTotalMoves()); assertEquals(0,result.getTotalCost());
    }
    @Test void boundedAltitudeRestrictionRetainsOriginalTwoDimensionalSemantics() {
        var baseline = flight(planner.planDeliveryPath(List.of(dispatch)));
        when(areas.getRestrictedAreas()).thenReturn(List.of(rectangle(0.0008,-0.0001,0.001,0.0001,10,20)));
        var path = flight(planner.planDeliveryPath(List.of(dispatch)));
        assertEquals(baseline.size(),path.size());
        for (int i=0;i<path.size();i++) { assertEquals(baseline.get(i).getLng(),path.get(i).getLng()); assertEquals(baseline.get(i).getLat(),path.get(i).getLat()); }
    }
    @Test void thinZoneBetweenMoveEndpointsCausesDetourOnBothLegs() {
        var zone = rectangle(0.00035,-0.0001,0.00037,0.0001,0,-1);
        var baseline = flight(planner.planDeliveryPath(List.of(dispatch)));
        when(areas.getRestrictedAreas()).thenReturn(List.of(zone));
        var path = flight(planner.planDeliveryPath(List.of(dispatch)));
        assertFalse(path.isEmpty());
        assertTrue(path.stream().anyMatch(p -> Math.abs(p.getLat()) > 0.0001));
        assertTrue(baseline.stream().allMatch(p -> Math.abs(p.getLat()) < 1e-12));
        // Independent edge intersection oracle, not the production helper.
        for (int i=1;i<path.size();i++) {
            var a=path.get(i-1); var b=path.get(i);
            for (double x : new double[]{0.00035,0.00037}) {
                if (!a.getLng().equals(b.getLng())) {
                    double t=(x-a.getLng())/(b.getLng()-a.getLng());
                    if (t>=0 && t<=1) assertTrue(Math.abs(a.getLat()+t*(b.getLat()-a.getLat())) > 0.0001);
                }
            }
        }
        assertEquals(0.0,path.getLast().getLng());
    }
    @Test void sourceOutagePreventsPlanning() {
        when(areas.getRestrictedAreas()).thenThrow(new AreaSourceException("offline"));
        assertThrows(AreaSourceException.class, () -> planner.planDeliveryPath(List.of(dispatch)));
    }
    @Test void insufficientCapacityDoesNotAssignDrone() {
        dispatch.getRequirements().setCapacity(11.0);
        assertTrue(planner.planDeliveryPath(List.of(dispatch)).getDronePaths().isEmpty());
    }
    @Test void blockedStartDoesNotCreateFlight() {
        when(areas.getRestrictedAreas()).thenReturn(List.of(rectangle(-0.0001,-0.0001,0.0001,0.0001,0,-1)));
        assertTrue(flight(planner.planDeliveryPath(List.of(dispatch))).isEmpty());
    }
}
