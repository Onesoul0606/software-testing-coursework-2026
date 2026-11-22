package ilp.ilp_submission_3;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ilp.ilp_submission_3.exception.GlobalExceptionHandler;
import ilp.ilp_submission_3.service.AreaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/** R7 error catalogue for the editor: failure classes E1-E9 (added 22 November 2026). */
@SpringBootTest
@AutoConfigureMockMvc
class ErrorCatalogueTests {
    /** Raw exception detail: a stack frame, an exception type or a Java/Spring/application package name. */
    static final Pattern LEAK = Pattern.compile(
            "\\bat [a-z]+(\\.[A-Za-z_$][\\w$]*)+\\(|\\b[A-Z]\\w*(Exception|Error)\\b|\\b(java|javax|jakarta|org\\.springframework|com\\.fasterxml|ilp\\.ilp_submission_\\d)\\.");

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired AreaService service;
    private final List<Object> observations = new ArrayList<>();

    private static final String VALID = """
        {"name":"catalogue","type":"no-fly","limits":{"lower":0,"upper":-1},
         "vertices":[{"lng":0.0,"lat":0.0},{"lng":2.0,"lat":0.0},{"lng":0.0,"lat":2.0}]}
        """;

    @BeforeEach void isolateEditorState() {
        service.getAllAreas(null, null).forEach(a -> service.deleteArea(a.getId()));
    }

    @AfterEach void retainObservationsAndReleaseState(TestInfo info) throws Exception {
        service.getAllAreas(null, null).forEach(a -> service.deleteArea(a.getId()));
        String destination = System.getProperty("st.technique.evidence.dir");
        if (destination != null) {
            Path folder = Path.of(destination);
            Files.createDirectories(folder);
            Files.writeString(folder.resolve("editor-" + info.getTestMethod().orElseThrow().getName() + ".json"),
                    json.writerWithDefaultPrettyPrinter().writeValueAsString(observations) + "\n");
        }
    }

    private void expectFailureClass(String id, MockHttpServletRequestBuilder request, int expectedStatus) throws Exception {
        var response = mvc.perform(request).andReturn().getResponse();
        check(id, expectedStatus, response.getStatus(), response.getContentAsString());
    }

    private void check(String id, int expectedStatus, int status, String text) throws Exception {
        var observation = new LinkedHashMap<String, Object>();
        observation.put("failure_class", id);
        observation.put("expected_status", expectedStatus);
        observation.put("actual_status", status);
        observation.put("body", text);
        observations.add(observation);
        assertEquals(expectedStatus, status, id + " status");
        JsonNode body = json.readTree(text);
        assertTrue(body.path("success").isBoolean() && !body.path("success").asBoolean(), id + " success=false");
        assertTrue(body.path("data").isNull() || body.path("data").isMissingNode(), id + " carries no data");
        assertFalse(body.path("error").asText().isBlank(), id + " has an error message");
        assertFalse(LEAK.matcher(text).find(), id + " exposes raw exception detail: " + text);
    }

    @Test void everyEditorFailureClassHasItsStatusEnvelopeAndNoRawExceptionDetail() throws Exception {
        int id = json.readTree(mvc.perform(post("/api/areas").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andReturn().getResponse().getContentAsString()).path("data").path("id").asInt();
        int absent = id + 1000;

        expectFailureClass("E1 create with unknown type",
                post("/api/areas").contentType(MediaType.APPLICATION_JSON).content(VALID.replace("no-fly", "unknown")), 400);
        expectFailureClass("E2 create with degenerate geometry",
                post("/api/areas").contentType(MediaType.APPLICATION_JSON).content(VALID.replace("\"lng\":0.0,\"lat\":2.0", "\"lng\":4.0,\"lat\":0.0")), 400);
        expectFailureClass("E3 malformed JSON body",
                post("/api/areas").contentType(MediaType.APPLICATION_JSON).content("{\"name\":"), 400);
        expectFailureClass("E4 non-numeric path identifier", get("/api/areas/not-a-number"), 400);
        expectFailureClass("E5 retrieve absent area", get("/api/areas/" + absent), 404);
        expectFailureClass("E6 update absent area",
                put("/api/areas/" + absent).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"absent\"}"), 404);
        expectFailureClass("E7 delete absent area", delete("/api/areas/" + absent), 404);
        expectFailureClass("E8 update with limits that contradict the type",
                put("/api/areas/" + id).contentType(MediaType.APPLICATION_JSON).content("{\"limits\":{\"lower\":10,\"upper\":20}}"), 400);

        var unexpected = new GlobalExceptionHandler().handleGenericException(
                new IllegalStateException("java.lang.IllegalStateException at ilp.ilp_submission_3.service.AreaService"));
        check("E9 unexpected server failure", 500, unexpected.getStatusCode().value(),
                json.writeValueAsString(unexpected.getBody()));

        assertEquals(9, observations.size(), "nine editor failure classes observed");
    }

    @Test void leakPatternRecognisesRawExceptionDetail() {
        // Calibrates the checker itself, so that a pass above is not vacuous.
        Map<String, Boolean> samples = new LinkedHashMap<>();
        samples.put("java.lang.NullPointerException: Cannot invoke", true);
        samples.put("at ilp.ilp_submission_3.service.AreaService.updateArea(AreaService.java:61)", true);
        samples.put("JSON parse error: com.fasterxml.jackson.core.JsonParseException", true);
        samples.put("Failed to convert value of type 'java.lang.String'", true);
        samples.put("Area not found", false);
        samples.put("No-fly limits must be lower=0, upper=-1", false);
        samples.put("An unexpected error occurred", false);
        samples.forEach((text, leak) -> assertEquals(leak, LEAK.matcher(text).find(), text));
    }
}
