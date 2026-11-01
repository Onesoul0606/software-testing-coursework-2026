package ilp.ilp_submission_2.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import ilp.ilp_submission_2.client.IlpRestClient;
import ilp.ilp_submission_2.model.LngLat;
import ilp.ilp_submission_2.model.RestrictedArea;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** LO3.1 category-partition and source-directed decision tests. */
class CourseworkTechniqueTests {
    private final ObjectMapper json = new ObjectMapper();
    private final List<Object> observations = new ArrayList<>();

    private record Point(double lng, double lat) {
        LngLat coordinate() { return new LngLat(lng, lat); }
    }

    private enum OriginalMeaning { NO_FLY, UNBOUNDED_NON_NO_FLY }
    private enum EditorMeaning { NO_FLY, BOUNDED }
    private enum Relationship { SAME_RING, OVERLAPPING_DISTINCT, DISJOINT }
    private enum Identity { COLLIDING_ID_AND_NAME, DISTINCT_ID_AND_NAME }

    private record Frame(String label, OriginalMeaning original, EditorMeaning editor,
                         Relationship relationship, Identity identity) {}
    private record ExpectedArea(int id, String name, int lower, int upper,
                                List<Point> vertices, boolean noFly) {}

    private static List<Point> ring(double offset) {
        return List.of(new Point(offset, 0), new Point(offset + 2, 0),
                       new Point(offset + 2, 2), new Point(offset, 2));
    }

    private static List<Point> editorRing(Relationship relationship) {
        if (relationship == Relationship.SAME_RING) {
            var base = ring(0);
            // A different start and reversed winding describe the same exact ring.
            return List.of(base.get(2), base.get(1), base.get(0), base.get(3));
        }
        return ring(relationship == Relationship.OVERLAPPING_DISTINCT ? 1 : 4);
    }

    private static List<Point> closedValues(List<Point> open) {
        var closed = new ArrayList<>(open);
        closed.add(open.getFirst());
        return List.copyOf(closed);
    }

    private static List<LngLat> coordinates(List<Point> points) {
        return points.stream().map(Point::coordinate).toList();
    }

    private static ExpectedArea actualValues(RestrictedArea area) {
        return new ExpectedArea(area.getId(), area.getName(), area.getLimits().getLower(),
                area.getLimits().getUpper(), area.getVertices().stream()
                .map(p -> new Point(p.getLng(), p.getLat())).toList(), area.isNoFlyZone());
    }

    @AfterEach void retainObservations(TestInfo info) throws Exception {
        String destination = System.getProperty("st.technique.evidence.dir");
        if (destination != null) {
            Path folder = Path.of(destination);
            Files.createDirectories(folder);
            Files.writeString(folder.resolve(info.getTestMethod().orElseThrow().getName() + ".json"),
                    json.writerWithDefaultPrettyPrinter().writeValueAsString(observations) + "\n");
        }
    }

    @Test void constrainedSourceFramesPreserveTheExpectedUnionAndAltitudeMeaning() throws Exception {
        List<Frame> frames = new ArrayList<>();
        // Constraints: relation/identity apply only when both lists are nonempty.
        for (OriginalMeaning original : OriginalMeaning.values())
            for (EditorMeaning editor : EditorMeaning.values())
                for (Relationship relationship : Relationship.values())
                    for (Identity identity : Identity.values())
                        frames.add(new Frame(original + "/" + editor + "/" + relationship + "/" + identity,
                                original, editor, relationship, identity));
        for (OriginalMeaning original : OriginalMeaning.values())
            frames.add(new Frame("ILP-only/" + original, original, null, null, null));
        for (EditorMeaning editor : EditorMeaning.values())
            frames.add(new Frame("Editor-only/" + editor, null, editor, null, null));
        frames.add(new Frame("both-valid-empty", null, null, null, null));

        for (Frame frame : frames) {
            List<RestrictedArea> originals = new ArrayList<>();
            List<EditorAreasResponse.Area> edited = new ArrayList<>();
            List<ExpectedArea> expected = new ArrayList<>();
            if (frame.original() != null) {
                boolean noFly = frame.original() == OriginalMeaning.NO_FLY;
                int lower = noFly ? 0 : 20;
                originals.add(new RestrictedArea(7, "original", new RestrictedArea.AltitudeLimits(lower, -1),
                                                coordinates(ring(0))));
                expected.add(new ExpectedArea(7, "original", lower, -1, closedValues(ring(0)), noFly));
            }
            if (frame.editor() != null) {
                boolean noFly = frame.editor() == EditorMeaning.NO_FLY;
                int lower = noFly ? 0 : 20, upper = noFly ? -1 : 40;
                boolean collision = frame.identity() == Identity.COLLIDING_ID_AND_NAME;
                int id = collision ? 7 : 99;
                String name = collision ? "original" : "editor";
                List<Point> points = editorRing(frame.relationship());
                edited.add(new EditorAreasResponse.Area(id, name, noFly ? "no-fly" : "restricted",
                        new RestrictedArea.AltitudeLimits(lower, upper), coordinates(points)));
                // Contract-derived truth table; no production key/normaliser supplies the expected answer.
                boolean duplicate = frame.original() == OriginalMeaning.NO_FLY && noFly
                        && frame.relationship() == Relationship.SAME_RING;
                if (!duplicate) expected.add(new ExpectedArea(id, name, lower, upper, closedValues(points), noFly));
            }

            var ilp = mock(IlpRestClient.class);
            when(ilp.getRestrictedAreas()).thenReturn(originals);
            var http = new RestTemplate();
            var server = MockRestServiceServer.createServer(http);
            var envelope = new EditorAreasResponse(true, new EditorAreasResponse.Data(edited), null);
            String body = json.writeValueAsString(envelope);
            server.expect(requestTo("http://editor/api/areas"))
                    .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
            var provider = new RestrictedAreaProvider(ilp, http, "http://editor/");
            var observation = new java.util.LinkedHashMap<String, Object>();
            observation.put("frame", frame);
            observation.put("original_input", json.valueToTree(originals));
            observation.put("editor_wire_input", body);
            observation.put("expected", List.copyOf(expected));
            observations.add(observation);
            var actual = provider.getRestrictedAreas().stream().map(CourseworkTechniqueTests::actualValues).toList();
            observation.put("actual", actual);
            assertEquals(expected, actual, frame.label());
            verify(ilp, times(1)).getRestrictedAreas();
            verifyNoMoreInteractions(ilp);
            server.verify();
        }
    }

    @Test void editorEnvelopeGuardsRefuseAtEachShortCircuitPosition() {
        // RestrictedAreaProvider lines 29-30: make earlier operands false before targeting the next one.
        Map<String, String> rejected = new java.util.LinkedHashMap<>();
        rejected.put("response-null", "null");
        rejected.put("success-null", "{\"data\":{\"areas\":[]}}");
        rejected.put("success-false", "{\"success\":false,\"data\":{\"areas\":[]}}");
        rejected.put("data-null", "{\"success\":true,\"data\":null}");
        rejected.put("areas-null", "{\"success\":true,\"data\":{\"areas\":null}}");
        var stimuli = new java.util.LinkedHashMap<>(rejected);
        stimuli.put("valid-empty-control", "{\"success\":true,\"data\":{\"areas\":[]}}");

        for (var stimulus : stimuli.entrySet()) {
            var ilp = mock(IlpRestClient.class);
            when(ilp.getRestrictedAreas()).thenReturn(List.of());
            var http = new RestTemplate();
            var server = MockRestServiceServer.createServer(http);
            server.expect(requestTo("http://editor/api/areas"))
                    .andRespond(withSuccess(stimulus.getValue(), MediaType.APPLICATION_JSON));
            var provider = new RestrictedAreaProvider(ilp, http, "http://editor");
            var observation = new java.util.LinkedHashMap<String, Object>();
            observation.put("case", stimulus.getKey());
            observation.put("wire_input", stimulus.getValue());
            observation.put("expected", rejected.containsKey(stimulus.getKey()) ? "AreaSourceException" : "empty list");
            observations.add(observation);
            if (rejected.containsKey(stimulus.getKey())) {
                var failure = assertThrows(AreaSourceException.class, provider::getRestrictedAreas, stimulus.getKey());
                observation.put("actual_exception", failure.getClass().getSimpleName());
            } else {
                var actual = provider.getRestrictedAreas();
                observation.put("actual", actual);
                assertTrue(actual.isEmpty());
            }
            verify(ilp, times(1)).getRestrictedAreas();
            server.verify();
        }
    }
}
