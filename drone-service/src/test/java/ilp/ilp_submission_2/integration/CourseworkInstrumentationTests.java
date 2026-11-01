package ilp.ilp_submission_2.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import ilp.ilp_submission_2.client.IlpRestClient;
import ilp.ilp_submission_2.config.AppConfig;
import ilp.ilp_submission_2.controller.DroneController;
import ilp.ilp_submission_2.controller.GlobalExceptionHandler;
import ilp.ilp_submission_2.dto.MedDispatchRec;
import ilp.ilp_submission_2.dto.IsInRegionRequest;
import ilp.ilp_submission_2.model.RestrictedArea;
import ilp.ilp_submission_2.service.*;
import org.junit.jupiter.api.*;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** LO2.3 instrumentation additions; separate from preparation tests. */
class CourseworkInstrumentationTests {
    private final ObjectMapper json = new ObjectMapper().findAndRegisterModules();
    private final Map<String, String> bodies = new ConcurrentHashMap<>();
    private final Map<String, Integer> statuses = new ConcurrentHashMap<>();
    private final List<String> received = new CopyOnWriteArrayList<>();
    private HttpServer server;
    private String base;

    @BeforeEach void startControlledWire() throws IOException {
        bodies.put("/drones", """
            [{"id":"d1","name":"controlled","capability":{"capacity":10,
              "cooling":true,"heating":true,"maxMoves":1000,"costPerMove":0.1,
              "costInitial":1,"costFinal":1}}]
            """);
        bodies.put("/service-points", """
            [{"id":1,"name":"depot","location":{"lng":0,"lat":0}}]
            """);
        bodies.put("/drones-for-service-points", """
            [{"servicePointId":1,"drones":[{"id":"d1","availability":[
              {"dayOfWeek":"MONDAY","from":"00:00:00","until":"23:59:59"}]}]}]
            """);
        bodies.put("/restricted-areas", """
            [{"id":1,"name":"original","limits":{"lower":0,"upper":-1},
              "vertices":[{"lng":0.002,"lat":0.001},{"lng":0.003,"lat":0.001},
              {"lng":0.003,"lat":0.002},{"lng":0.002,"lat":0.002}]}]
            """);
        bodies.put("/editor/api/areas", """
            {"success":true,"data":{"areas":[{"id":1,"name":"edited","type":"no-fly",
             "limits":{"lower":0,"upper":-1},"vertices":[{"lng":0.002,"lat":-0.002},
             {"lng":0.003,"lat":-0.002},{"lng":0.003,"lat":-0.001},{"lng":0.002,"lat":-0.001}]}]}}
            """);
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            received.add(path);
            byte[] bytes = bodies.getOrDefault(path, "{}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(statuses.getOrDefault(path, 200), bytes.length);
            try (var out = exchange.getResponseBody()) { out.write(bytes); }
            finally { exchange.close(); }
        });
        server.start();
        base = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach void stopOwnedServer() { server.stop(0); }

    /** Records actual execution, delegates unchanged, and never consumes the body. */
    private RestTemplate observedHttp(List<Map<String, Object>> events) {
        RestTemplate http = new AppConfig().restTemplate(2000, 5000);
        ClientHttpRequestInterceptor observer = (request, body, execution) -> {
            events.add(Map.of("event", "attempt", "url", request.getURI().toString(),
                              "method", request.getMethod().name()));
            try {
                var response = execution.execute(request, body);
                events.add(Map.of("event", "http-response", "url", request.getURI().toString(),
                                  "status", response.getStatusCode().value()));
                return response;
            } catch (IOException | RuntimeException ex) {
                events.add(Map.of("event", "execution-exception", "url", request.getURI().toString(),
                                  "exception", ex.getClass().getSimpleName()));
                throw ex;
            }
        };
        http.getInterceptors().add(observer);
        return http;
    }

    private MedDispatchRec dispatch() throws IOException {
        return json.readValue("""
            {"id":7,"date":"2026-10-12","time":"12:00:00","delivery":{"lng":0.0009,"lat":0},
             "requirements":{"capacity":1,"cooling":false,"heating":false}}
            """, MedDispatchRec.class);
    }

    private void evidence(String name, Object value) throws IOException {
        String destination = System.getProperty("st.evidence.dir");
        if (destination != null) {
            Path folder = Path.of(destination);
            Files.createDirectories(folder);
            Files.writeString(folder.resolve(name + ".json"),
                              json.writerWithDefaultPrettyPrinter().writeValueAsString(value) + "\n");
        }
    }

    @Test void realDualSourceCallThroughRecordsMergedReturnAndPreservesHealthyResult() throws Exception {
        RestTemplate plain = new AppConfig().restTemplate(2000, 5000);
        IlpRestClient plainClient = new IlpRestClient(base + "/", plain);
        var control = new PathPlanningService(plainClient, new GeometryService(),
                new RestrictedAreaProvider(plainClient, plain, base + "/editor"))
                .planDeliveryPath(List.of(dispatch()));
        received.clear();
        List<Map<String, Object>> events = new ArrayList<>();
        RestTemplate http = observedHttp(events);
        IlpRestClient client = new IlpRestClient(base + "/", http);
        RestrictedAreaProvider provider = spy(new RestrictedAreaProvider(client, http, base + "/editor"));
        List<Object> returns = new ArrayList<>();
        doAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            List<RestrictedArea> result = (List<RestrictedArea>) invocation.callRealMethod();
            returns.add(json.valueToTree(result)); // Detached diagnostic values; the original list still reaches the planner.
            return result;
        }).when(provider).getRestrictedAreas();
        var actual = new PathPlanningService(client, new GeometryService(), provider)
                .planDeliveryPath(List.of(dispatch()));
        assertEquals(json.valueToTree(control), json.valueToTree(actual), "observer healthy control");
        assertFalse(actual.getDronePaths().getFirst().getDeliveries().getFirst().getFlightPath().isEmpty());
        verify(provider, times(1)).getRestrictedAreas();
        assertEquals(List.of("/drones", "/service-points", "/restricted-areas", "/editor/api/areas",
                             "/drones-for-service-points"), received);
        var merged = json.valueToTree(returns.getFirst());
        assertEquals(2, merged.size());
        assertEquals("original", merged.get(0).path("name").asText());
        assertEquals("edited", merged.get(1).path("name").asText());
        assertEquals(5, merged.get(0).path("vertices").size());
        assertEquals(5, merged.get(1).path("vertices").size());
        assertEquals(-1, merged.get(1).path("limits").path("upper").asInt());
        assertEquals(5, events.stream().filter(e -> e.get("event").equals("attempt")).count());
        assertEquals(5, events.stream().filter(e -> e.get("event").equals("http-response") &&
                                                  e.get("status").equals(200)).count());
        evidence("healthy-call-through", Map.of("events", events, "received", received,
                "provider_returns", returns, "control", control, "observed", actual));
    }

    @Test void targetedWireFailuresDistinguishHttpResponseFromSuccessfulParsing() throws Exception {
        List<Object> observations = new ArrayList<>();
        for (String kind : List.of("http-error", "malformed-json")) {
            statuses.put("/restricted-areas", kind.equals("http-error") ? 503 : 200);
            bodies.put("/restricted-areas", kind.equals("http-error") ? "{\"error\":\"controlled\"}" : "[{bad-json");
            received.clear();
            List<Map<String, Object>> events = new ArrayList<>();
            RestTemplate http = observedHttp(events);
            IlpRestClient client = new IlpRestClient(base + "/", http);
            var provider = new RestrictedAreaProvider(client, http, base + "/editor");
            assertThrows(AreaSourceException.class, () -> new PathPlanningService(client,
                    new GeometryService(), provider).planDeliveryPath(List.of(dispatch())));
            assertEquals(List.of("/drones", "/service-points", "/restricted-areas"), received);
            assertEquals(statuses.get("/restricted-areas"), events.getLast().get("status"));
            observations.add(Map.of("fault", kind, "events", List.copyOf(events),
                                    "received", List.copyOf(received), "provider_refused", true));
        }
        evidence("targeted-wire-failures", observations);
    }

    @Test void realRefusedConnectionRecordsAttemptAndExceptionWithoutHttpResponse() throws Exception {
        server.stop(0);
        List<Map<String, Object>> events = new ArrayList<>();
        var client = new IlpRestClient(base + "/", observedHttp(events));
        assertThrows(ResourceAccessException.class, client::getRestrictedAreas);
        assertEquals(List.of("attempt", "execution-exception"),
                     events.stream().map(e -> e.get("event")).toList());
        assertTrue(received.isEmpty());
        evidence("refused-connection", Map.of("events", events, "server_received", received,
                 "boundary", "Integration actual client; not System planner-stage observation"));
    }

    @Test void mvcEmptyDispatchProvesNoPlannerInvocationAtControllerBoundary() throws Exception {
        PathPlanningService planner = mock(PathPlanningService.class);
        var controller = new DroneController(mock(DroneQueryService.class),
                mock(DroneAvailabilityService.class), planner, mock(GeoJsonService.class));
        var mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        var result = mvc.perform(post("/api/v1/calcDeliveryPath")
                .contentType("application/json").content("[]"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalCost").value(0))
                .andExpect(jsonPath("$.totalMoves").value(0))
                .andExpect(jsonPath("$.dronePaths").isEmpty()).andReturn();
        verifyNoInteractions(planner);
        evidence("empty-controller", Map.of("body", result.getResponse().getContentAsString(),
                 "planner_invocations", 0, "boundary", "actual MVC/controller; planner substituted"));
    }

    @Test void enclosedClearStartRecordsRealNeighbourProbesAndIncompleteOutwardRefusal() throws Exception {
        double[][] bounds = {{-.00005,-.00005,-.000025,.00005}, {.000025,-.00005,.00005,.00005},
                             {-.000025,-.00005,.000025,-.000025}, {-.000025,.000025,.000025,.00005}};
        List<Object> frame = new ArrayList<>();
        for (int i = 0; i < bounds.length; i++) {
            double[] r = bounds[i];
            frame.add(Map.of("id", 20+i, "name", "frame-"+i, "limits", Map.of("lower",0,"upper",-1),
                    "vertices", List.of(Map.of("lng",r[0],"lat",r[1]), Map.of("lng",r[2],"lat",r[1]),
                                        Map.of("lng",r[2],"lat",r[3]), Map.of("lng",r[0],"lat",r[3]))));
        }
        bodies.put("/restricted-areas", json.writeValueAsString(frame));
        List<Map<String,Object>> events = new ArrayList<>();
        RestTemplate http = observedHttp(events);
        var client = new IlpRestClient(base+"/", http);
        var geometry = spy(new GeometryService());
        List<Map<String,Object>> probes = new ArrayList<>();
        doAnswer(invocation -> {
            IsInRegionRequest query = invocation.getArgument(0);
            boolean answer = (boolean) invocation.callRealMethod();
            probes.add(Map.of("lng", query.getPosition().getLng(), "lat", query.getPosition().getLat(),
                              "inside", answer));
            return answer;
        }).when(geometry).isInRegion(any(IsInRegionRequest.class));
        var result = new PathPlanningService(client, geometry,
                new RestrictedAreaProvider(client,http,base+"/editor")).planDeliveryPath(List.of(dispatch()));
        assertEquals(1, result.getDronePaths().size());
        assertEquals(7, result.getDronePaths().getFirst().getDeliveries().getFirst().getDeliveryId());
        assertTrue(result.getDronePaths().getFirst().getDeliveries().getFirst().getFlightPath().isEmpty());
        assertTrue(probes.stream().anyMatch(p -> {
            double x = (double) p.get("lng"), y = (double) p.get("lat");
            return (x != 0 || y != 0) && Math.abs(x) < .0002 && Math.abs(y) < .0002;
        }), "actual neighbour queries, rather than only blocked-start/target checks");
        assertEquals(5, events.stream().filter(e -> e.get("event").equals("http-response") &&
                                                  e.get("status").equals(200)).count());
        evidence("enclosed-clear-start", Map.of("frame",frame,"events",events,"geometry_probes",probes,
                "response",result,"scope","Real neighbour probes and outward refusal; not cap exhaustion or failed return"));
    }
}
