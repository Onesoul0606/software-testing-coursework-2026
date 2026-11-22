package ilp.ilp_submission_2.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import ilp.ilp_submission_2.controller.DroneController;
import ilp.ilp_submission_2.controller.GlobalExceptionHandler;
import ilp.ilp_submission_2.service.DroneAvailabilityService;
import ilp.ilp_submission_2.service.DroneQueryService;
import ilp.ilp_submission_2.service.GeoJsonService;
import ilp.ilp_submission_2.service.PathPlanningService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** R7 error catalogue for the planner: failure classes E10-E12 (added 22 November 2026). */
class ErrorCatalogueTests {
    /** Raw exception detail: a stack frame, an exception type or a Java/Spring/application package name. */
    private static final Pattern LEAK = Pattern.compile(
            "\\bat [a-z]+(\\.[A-Za-z_$][\\w$]*)+\\(|\\b[A-Z]\\w*(Exception|Error)\\b|\\b(java|javax|jakarta|org\\.springframework|com\\.fasterxml|ilp\\.ilp_submission_\\d)\\.");
    private static final String DISPATCH = """
        [{"id":7,"date":"2026-10-12","time":"12:00:00","delivery":{"lng":0.0009,"lat":0},
          "requirements":{"capacity":1,"cooling":false,"heating":false}}]
        """;

    private final ObjectMapper json = new ObjectMapper();
    private final List<Object> observations = new ArrayList<>();
    private final PathPlanningService planner = mock(PathPlanningService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new DroneController(mock(DroneQueryService.class),
            mock(DroneAvailabilityService.class), planner, mock(GeoJsonService.class)))
            .setControllerAdvice(new GlobalExceptionHandler()).build();

    @AfterEach void retainObservations(TestInfo info) throws Exception {
        String destination = System.getProperty("st.technique.evidence.dir");
        if (destination != null) {
            Path folder = Path.of(destination);
            Files.createDirectories(folder);
            Files.writeString(folder.resolve("planner-" + info.getTestMethod().orElseThrow().getName() + ".json"),
                    json.writerWithDefaultPrettyPrinter().writeValueAsString(observations) + "\n");
        }
    }

    private String observe(String id, String requestBody, int expectedStatus) throws Exception {
        var response = mvc.perform(post("/api/v1/calcDeliveryPath").contentType("application/json")
                .content(requestBody)).andReturn().getResponse();
        String text = response.getContentAsString();
        var observation = new LinkedHashMap<String, Object>();
        observation.put("failure_class", id);
        observation.put("expected_status", expectedStatus);
        observation.put("actual_status", response.getStatus());
        observation.put("body", text);
        observations.add(observation);
        assertEquals(expectedStatus, response.getStatus(), id + " status");
        assertFalse(LEAK.matcher(text).find(), id + " exposes raw exception detail: " + text);
        return text;
    }

    @Test void everyPlannerFailureClassHasItsStatusFormatAndNoRawExceptionDetail() throws Exception {
        assertEquals("", observe("E10 malformed dispatch body", "[{\"id\":", 400), "V2 keeps an empty 400 body");

        when(planner.planDeliveryPath(anyList())).thenThrow(
                new AreaSourceException("java.net.ConnectException at ilp.ilp_submission_2.client.IlpRestClient"));
        var refusal = json.readTree(observe("E11 required restriction source unavailable", DISPATCH, 503));
        assertEquals(1, refusal.size(), "only the generic error field");
        assertEquals("Required upstream data unavailable or invalid", refusal.path("error").asText());

        assertEquals("", observe("E12 dispatch without delivery coordinates",
                DISPATCH.replace("\"delivery\":{\"lng\":0.0009,\"lat\":0},", ""), 400), "V2 keeps an empty 400 body");

        assertEquals(3, observations.size(), "three planner failure classes observed");
    }
}
