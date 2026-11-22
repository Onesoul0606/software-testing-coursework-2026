package ilp.ilp_submission_3;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import ilp.ilp_submission_3.model.LngLat;
import ilp.ilp_submission_3.service.AreaService;
import ilp.ilp_submission_3.service.ValidationService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/** LO3.1 boundary selection and independent CRUD transition model. */
@SpringBootTest
@AutoConfigureMockMvc
class CourseworkTechniqueTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired AreaService service;
    @Autowired ValidationService validation;
    private final List<Object> observations = new ArrayList<>();

    @BeforeEach void isolateEditorState() {
        service.getAllAreas(null, null).forEach(a -> service.deleteArea(a.getId()));
    }

    @AfterEach void retainEvidenceAndReleaseState(TestInfo info) throws Exception {
        service.getAllAreas(null, null).forEach(a -> service.deleteArea(a.getId()));
        assertTrue(service.getAllAreas(null, null).isEmpty(), "test-owned editor state released");
        String destination = System.getProperty("st.technique.evidence.dir");
        if (destination != null) {
            Path folder = Path.of(destination);
            Files.createDirectories(folder);
            Files.writeString(folder.resolve(info.getTestMethod().orElseThrow().getName() + ".json"),
                    json.writerWithDefaultPrettyPrinter().writeValueAsString(
                            Map.of("observations", observations, "cleanup_remaining_areas", 0)) + "\n");
        }
    }

    @Test void coordinateRangeNeighboursFollowTheInclusiveContract() {
        record CoordinateCase(String label, double lng, double lat, boolean accepted) {}
        List<CoordinateCase> cases = new ArrayList<>();
        cases.add(new CoordinateCase("interior-control", 0, 0, true));
        for (boolean longitude : new boolean[]{true, false}) {
            double lower = longitude ? -180 : -90, upper = -lower;
            String axis = longitude ? "longitude" : "latitude";
            double[] values = {Math.nextDown(lower), lower, Math.nextUp(lower),
                               Math.nextDown(upper), upper, Math.nextUp(upper)};
            boolean[] accepted = {false, true, true, true, true, false};
            String[] labels = {"below-lower", "exact-lower", "inside-lower", "inside-upper", "exact-upper", "above-upper"};
            for (int i = 0; i < values.length; i++)
                cases.add(new CoordinateCase(axis + "/" + labels[i], longitude ? values[i] : 0,
                                             longitude ? 0 : values[i], accepted[i]));
        }
        for (CoordinateCase sample : cases) {
            boolean actual = validation.isValidCoordinate(new LngLat(sample.lng(), sample.lat()));
            observations.add(Map.of("case", sample.label(), "lng", sample.lng(), "lat", sample.lat(),
                                    "expected", sample.accepted(), "actual", actual));
            assertEquals(sample.accepted(), actual, sample.label());
        }
    }

    private enum Action { CREATE, GET, UPDATE, DELETE }
    private record Command(String label, Action action, String alias, ObjectNode payload, boolean valid) {}
    private record Reply(int status, JsonNode body) {}

    private Reply request(MockHttpServletRequestBuilder request) throws Exception {
        var result = mvc.perform(request).andReturn().getResponse();
        return new Reply(result.getStatus(), json.readTree(result.getContentAsString()));
    }

    private ObjectNode object(String text) throws Exception { return (ObjectNode) json.readTree(text); }

    private ObjectNode area(String name, boolean bounded) throws Exception {
        ObjectNode result = object("""
            {"name":"placeholder","type":"no-fly","limits":{"lower":0,"upper":-1},
             "vertices":[{"lng":0.0,"lat":0.0},{"lng":2.0,"lat":0.0},{"lng":0.0,"lat":2.0}]}
            """);
        result.put("name", name);
        if (bounded) {
            result.put("type", "restricted");
            result.set("limits", object("{\"lower\":10,\"upper\":20}"));
        }
        return result;
    }

    /** Independent test map: submitted values drive transitions; IDs/timestamps are opaque server handles. */
    private class CrudModel {
        final Map<String, Integer> handles = new HashMap<>();
        final Set<Integer> allocated = new HashSet<>();
        final Map<Integer, ObjectNode> records = new LinkedHashMap<>();
        final Map<Integer, String> acceptedUpdateTimes = new HashMap<>();

        Map<Integer, ObjectNode> snapshot() {
            Map<Integer, ObjectNode> result = new LinkedHashMap<>();
            records.forEach((id, value) -> result.put(id, value.deepCopy()));
            return result;
        }

        ObjectNode closeSubmittedValues(ObjectNode value) {
            ObjectNode result = value.deepCopy();
            ArrayNode vertices = (ArrayNode) result.path("vertices");
            if (!vertices.get(0).equals(vertices.get(vertices.size() - 1)))
                vertices.add(vertices.get(0).deepCopy());
            return result;
        }

        void assertRecord(int id, JsonNode actual) {
            ObjectNode content = ((ObjectNode) actual).deepCopy();
            String updatedAt = content.remove("updatedAt").asText();
            LocalDateTime.parse(updatedAt);
            assertEquals(records.get(id), content, "independent accepted fields and retained createdAt");
            assertEquals(acceptedUpdateTimes.get(id), updatedAt, "last accepted timestamp retained by retrieval/self-loop");
        }

        void assertWholeState(Map<String, Object> observation) throws Exception {
            Reply listed = request(get("/api/areas"));
            observation.put("list_response", listed);
            assertEquals(200, listed.status());
            assertTrue(listed.body().path("success").asBoolean());
            JsonNode areas = listed.body().path("data").path("areas");
            assertTrue(areas.isArray());
            assertEquals(records.size(), listed.body().path("data").path("total").asInt(-1));
            assertEquals(records.size(), areas.size());
            Set<Integer> listedIds = new HashSet<>();
            for (JsonNode item : areas) {
                int id = item.path("id").asInt();
                assertTrue(listedIds.add(id), "no duplicate list ID");
                assertTrue(records.containsKey(id), "no unexpected published record");
                assertRecord(id, item);
            }
            assertEquals(records.keySet(), listedIds);
            Map<Integer, Reply> retrieved = new LinkedHashMap<>();
            observation.put("retrieved", retrieved);
            for (int id : records.keySet()) {
                Reply reply = request(get("/api/areas/" + id));
                retrieved.put(id, reply);
                assertEquals(200, reply.status());
                assertTrue(reply.body().path("success").asBoolean());
                assertRecord(id, reply.body().path("data"));
            }
        }

        void execute(Command command) throws Exception {
            Integer id = handles.get(command.alias());
            boolean present = id != null && records.containsKey(id);
            int expectedStatus = switch (command.action()) {
                case CREATE -> command.valid() ? 201 : 400;
                case GET, DELETE -> present ? 200 : 404;
                case UPDATE -> !command.valid() ? 400 : present ? 200 : 404;
            };
            var observation = new LinkedHashMap<String, Object>();
            observation.put("command", command);
            observation.put("model_before", snapshot());
            observation.put("expected_status", expectedStatus);
            observations.add(observation);
            String path = "/api/areas/" + id;
            MockHttpServletRequestBuilder stimulus = switch (command.action()) {
                case CREATE -> post("/api/areas");
                case GET -> get(path);
                case UPDATE -> put(path);
                case DELETE -> delete(path);
            };
            if (command.payload() != null)
                stimulus.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(command.payload()));
            Reply actual = request(stimulus);
            observation.put("actual_response", actual);
            assertEquals(expectedStatus, actual.status(), command.label());
            assertEquals(expectedStatus < 400, actual.body().path("success").asBoolean());

            if (expectedStatus == 201) {
                JsonNode data = actual.body().path("data");
                assertTrue(data.path("id").canConvertToInt());
                id = data.path("id").asInt();
                assertTrue(allocated.add(id), "an accepted ID cannot be reused within this running instance");
                handles.put(command.alias(), id);
                String createdAt = data.path("createdAt").asText();
                LocalDateTime.parse(createdAt);
                ObjectNode expected = closeSubmittedValues(command.payload());
                expected.put("id", id).put("createdAt", createdAt);
                records.put(id, expected);
            } else if (expectedStatus == 200 && command.action() == Action.UPDATE) {
                ObjectNode candidate = records.get(id).deepCopy();
                command.payload().fields().forEachRemaining(field -> {
                    if (!field.getValue().isNull()) candidate.set(field.getKey(), field.getValue().deepCopy());
                });
                records.put(id, closeSubmittedValues(candidate));
            } else if (expectedStatus == 200 && command.action() == Action.DELETE) {
                records.remove(id);
                acceptedUpdateTimes.remove(id);
                assertTrue(actual.body().path("data").isNull());
            }
            if (expectedStatus == 201 || (expectedStatus == 200 && command.action() == Action.UPDATE)) {
                String updatedAt = actual.body().path("data").path("updatedAt").asText();
                LocalDateTime.parse(updatedAt); // no strictly increasing clock rule
                acceptedUpdateTimes.put(id, updatedAt);
                assertRecord(id, actual.body().path("data"));
            } else if (expectedStatus == 200 && command.action() == Action.GET) {
                assertRecord(id, actual.body().path("data"));
            } else if (expectedStatus >= 400) {
                assertTrue(actual.body().path("data").isNull() || actual.body().path("data").isMissingNode());
                assertFalse(actual.body().path("error").asText().isBlank());
                // No model change: refused create/update and absent-resource operations are self-loops.
                assertEquals(observation.get("model_before"), snapshot());
            }
            observation.put("model_after", snapshot());
            assertWholeState(observation); // includes every unaffected record, without list-order assumptions
        }
    }

    @Test void independentCrudModelChecksAcceptedTransitionsAndRejectedSelfLoops() throws Exception {
        var model = new CrudModel();
        var commands = List.of(
                new Command("create-A", Action.CREATE, "A", area("Alpha", false), true),
                new Command("create-B", Action.CREATE, "B", area("Beta", true), true),
                new Command("retrieve-A", Action.GET, "A", null, true),
                new Command("rename-A-retain-null-and-omitted", Action.UPDATE, "A",
                        object("{\"name\":\"Alpha renamed\",\"type\":null,\"limits\":null}"), true),
                new Command("retrieve-unaffected-B", Action.GET, "B", null, true),
                new Command("compatible-type-and-limits-A", Action.UPDATE, "A",
                        object("{\"type\":\"restricted\",\"limits\":{\"lower\":20,\"upper\":40}}"), true),
                new Command("reject-incompatible-type-A", Action.UPDATE, "A",
                        object("{\"name\":\"must not leak\",\"type\":\"no-fly\"}"), false),
                new Command("reject-degenerate-geometry-A", Action.UPDATE, "A",
                        object("{\"name\":\"must not leak\",\"vertices\":[{\"lng\":0.0,\"lat\":0.0},{\"lng\":1.0,\"lat\":1.0},{\"lng\":2.0,\"lat\":2.0}]}"), false),
                new Command("reject-create-C", Action.CREATE, "C",
                        area("Rejected", true).put("type", "unknown"), false),
                new Command("retrieve-unchanged-A", Action.GET, "A", null, true),
                new Command("delete-A", Action.DELETE, "A", null, true),
                new Command("retrieve-absent-A", Action.GET, "A", null, true),
                new Command("valid-update-absent-A", Action.UPDATE, "A", object("{\"name\":\"absent\"}"), true),
                new Command("repeat-delete-A", Action.DELETE, "A", null, true),
                new Command("create-C-after-delete", Action.CREATE, "C", area("Gamma", false), true),
                new Command("retrieve-retained-B", Action.GET, "B", null, true),
                new Command("delete-B", Action.DELETE, "B", null, true),
                new Command("delete-C", Action.DELETE, "C", null, true));
        Map<String, Object> initial = new LinkedHashMap<>();
        initial.put("label", "initial-empty-control");
        observations.add(initial);
        model.assertWholeState(initial);
        for (Command command : commands) model.execute(command);
    }

    /** Added 22 November 2026: the four transitions the first trace left out (M10, M12, M13, M15). */
    @Test void independentCrudModelCoversRemainingNoFlyAndBoundedTransitions() throws Exception {
        var model = new CrudModel();
        var commands = List.of(
                new Command("create-N", Action.CREATE, "N", area("November", false), true),
                new Command("create-B", Action.CREATE, "B", area("Bravo", true), true),
                new Command("M13-reject-incompatible-type-N", Action.UPDATE, "N",
                        object("{\"name\":\"must not leak\",\"type\":\"restricted\"}"), false),
                new Command("M15-reject-degenerate-geometry-N", Action.UPDATE, "N",
                        object("{\"name\":\"must not leak\",\"vertices\":[{\"lng\":0.0,\"lat\":0.0},{\"lng\":1.0,\"lat\":1.0},{\"lng\":2.0,\"lat\":2.0}]}"), false),
                new Command("retrieve-unchanged-N", Action.GET, "N", null, true),
                new Command("M10-rename-B-retain-null-and-omitted", Action.UPDATE, "B",
                        object("{\"name\":\"Bravo renamed\",\"type\":null,\"limits\":null}"), true),
                new Command("M12-convert-B-to-no-fly", Action.UPDATE, "B",
                        object("{\"type\":\"no-fly\",\"limits\":{\"lower\":0,\"upper\":-1}}"), true),
                new Command("retrieve-converted-B", Action.GET, "B", null, true),
                new Command("delete-N", Action.DELETE, "N", null, true),
                new Command("delete-B", Action.DELETE, "B", null, true));
        Map<String, Object> initial = new LinkedHashMap<>();
        initial.put("label", "initial-empty-control");
        observations.add(initial);
        model.assertWholeState(initial);
        for (Command command : commands) model.execute(command);
    }
}
