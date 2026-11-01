package ilp.ilp_submission_2.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import ilp.ilp_submission_2.client.IlpRestClient;
import ilp.ilp_submission_2.model.*;
import org.junit.jupiter.api.*;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import org.springframework.http.MediaType;

class RestrictedAreaProviderTests {
    private final IlpRestClient ilp = mock(IlpRestClient.class);
    private final RestTemplate http = new RestTemplate();
    private final MockRestServiceServer server = MockRestServiceServer.createServer(http);
    private final RestrictedAreaProvider provider = new RestrictedAreaProvider(ilp, http, "http://editor/");
    static List<LngLat> triangle() { return List.of(new LngLat(-3.2,55.9),new LngLat(-3.1,55.9),new LngLat(-3.1,56.0)); }
    static RestrictedArea area(int id, int lower, int upper, List<LngLat> vertices) {
        return new RestrictedArea(id,"original", new RestrictedArea.AltitudeLimits(lower,upper),vertices);
    }
    private void editor(String body) {
        server.expect(requestTo("http://editor/api/areas")).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
    }
    @Test void convertsNoFlyAndClosesOpenPolygon() {
        var converted = EditorAreaAdapter.convert(new EditorAreasResponse.Area(2,"edited","no-fly",
            new RestrictedArea.AltitudeLimits(0,-1),triangle()));
        assertTrue(converted.isNoFlyZone());
        assertEquals(4,converted.getVertices().size());
        assertEquals(-3.2,converted.getVertices().getLast().getLng());
        assertEquals("edited",converted.getName());
    }
    @Test void preservesBoundedRestrictionWithoutMakingItNoFly() {
        var converted = EditorAreaAdapter.convert(new EditorAreasResponse.Area(1,"bounded","restricted",
            new RestrictedArea.AltitudeLimits(20,50),triangle()));
        assertFalse(converted.isNoFlyZone());
        assertEquals(20,converted.getLimits().getLower());
        assertEquals(50,converted.getLimits().getUpper());
    }
    @Test void rejectsInconsistentTypeAndLimits() {
        assertThrows(AreaSourceException.class, () -> EditorAreaAdapter.convert(new EditorAreasResponse.Area(1,"x",
            "no-fly",new RestrictedArea.AltitudeLimits(10,30),triangle())));
        assertThrows(AreaSourceException.class, () -> EditorAreaAdapter.convert(new EditorAreasResponse.Area(1,"x",
            "restricted",new RestrictedArea.AltitudeLimits(0,-1),triangle())));
        assertThrows(AreaSourceException.class, () -> EditorAreaAdapter.convert(new EditorAreasResponse.Area(1,"x",
            "unknown",new RestrictedArea.AltitudeLimits(0,-1),triangle())));
    }
    @Test void rejectsNullOutOfRangeAndDegenerateVertices() {
        assertThrows(AreaSourceException.class, () -> AreaNormalizer.normalize(area(1,0,-1,Arrays.asList(null,null,null))));
        assertThrows(AreaSourceException.class, () -> AreaNormalizer.normalize(area(1,0,-1,
            List.of(new LngLat(181.0,0.0),new LngLat(1.0,0.0),new LngLat(0.0,1.0)))));
        assertThrows(AreaSourceException.class, () -> AreaNormalizer.normalize(area(1,0,-1,
            List.of(new LngLat(0.0,0.0),new LngLat(1.0,1.0),new LngLat(2.0,2.0)))));
    }
    @Test void rejectsSelfIntersectingPolygon() {
        assertThrows(AreaSourceException.class, () -> AreaNormalizer.normalize(area(1,0,-1,
            List.of(new LngLat(0.0,0.0),new LngLat(2.0,2.0),new LngLat(0.0,2.0),new LngLat(2.0,0.0)))));
    }
    @Test void duplicateKeyIgnoresRotationWindingIdAndNameButKeepsLimits() {
        var a = AreaNormalizer.normalize(area(1,0,-1,triangle()));
        var b = AreaNormalizer.normalize(area(99,0,-1,List.of(triangle().get(1),triangle().get(0),triangle().get(2))));
        assertEquals(AreaNormalizer.key(a),AreaNormalizer.key(b));
        assertNotEquals(AreaNormalizer.key(a),AreaNormalizer.key(AreaNormalizer.normalize(area(1,10,20,triangle()))));
    }
    @Test void unionsBothSourcesWithoutIdCollisionAndDeduplicatesGeometry() throws Exception {
        when(ilp.getRestrictedAreas()).thenReturn(List.of(area(1,0,-1,triangle())));
        var shifted = List.of(new LngLat(-3.0,55.9),new LngLat(-2.9,55.9),new LngLat(-2.9,56.0));
        var response = new EditorAreasResponse(true,new EditorAreasResponse.Data(List.of(
            new EditorAreasResponse.Area(1,"new","no-fly",new RestrictedArea.AltitudeLimits(0,-1),shifted),
            new EditorAreasResponse.Area(9,"duplicate","no-fly",new RestrictedArea.AltitudeLimits(0,-1),triangle()))),null);
        editor(new ObjectMapper().writeValueAsString(response));
        var result = provider.getRestrictedAreas();
        assertEquals(2,result.size());
        assertEquals("original",result.getFirst().getName());
        assertEquals("new",result.getLast().getName());
        server.verify();
    }
    @Test void rejectsMalformedOrUnsuccessfulEditorEnvelope() {
        when(ilp.getRestrictedAreas()).thenReturn(List.of());
        editor("{\"success\":false,\"data\":null}");
        assertThrows(AreaSourceException.class, provider::getRestrictedAreas);
        server.verify();
    }
    @Test void editorHttpFailureDoesNotFallBackToEmptyList() {
        when(ilp.getRestrictedAreas()).thenReturn(List.of());
        server.expect(requestTo("http://editor/api/areas")).andRespond(withServerError());
        assertThrows(AreaSourceException.class, provider::getRestrictedAreas);
        server.verify();
    }
    @Test void rejectsNullOriginalSnapshotAndPropagatesOriginalFailure() {
        when(ilp.getRestrictedAreas()).thenReturn(null);
        assertThrows(AreaSourceException.class, provider::getRestrictedAreas);
        when(ilp.getRestrictedAreas()).thenThrow(new org.springframework.web.client.ResourceAccessException("offline"));
        assertThrows(AreaSourceException.class, provider::getRestrictedAreas);
    }
    @Test void missingJsonCoordinateRemainsNullAndIsRejected() throws Exception {
        var wire = new ObjectMapper().readValue("""
            {"id":1,"name":"x","type":"no-fly","limits":{"lower":0,"upper":-1},
             "vertices":[{"lng":1},{"lng":2,"lat":2},{"lng":3,"lat":1}]}
            """,EditorAreasResponse.Area.class);
        assertThrows(AreaSourceException.class, () -> EditorAreaAdapter.convert(wire));
    }
    @Test void preservesOriginalUnboundedAltitudeRestriction() {
        var normalized = AreaNormalizer.normalize(area(1,20,-1,triangle()));
        assertFalse(normalized.isNoFlyZone());
        assertEquals(-1,normalized.getLimits().getUpper());
    }
}
