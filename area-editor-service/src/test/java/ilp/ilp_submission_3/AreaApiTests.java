package ilp.ilp_submission_3;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import ilp.ilp_submission_3.service.AreaService;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
class AreaApiTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired AreaService service;
    static final String VALID = """
        {"name":"Fixture zone","type":"no-fly","limits":{"lower":0,"upper":-1},
         "vertices":[{"lng":-3.2,"lat":55.9},{"lng":-3.1,"lat":55.9},{"lng":-3.1,"lat":56.0}]}
        """;
    @BeforeEach void clear() { service.getAllAreas(null,null).forEach(a -> service.deleteArea(a.getId())); }
    private int create() throws Exception {
        var result = mvc.perform(post("/api/areas").contentType(MediaType.APPLICATION_JSON).content(VALID))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.vertices.length()").value(4)).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).path("data").path("id").asInt();
    }
    @Test void completeCrudLifecycleAndFiltering() throws Exception {
        int id = create();
        mvc.perform(get("/api/areas/"+id)).andExpect(status().isOk()).andExpect(jsonPath("$.data.type").value("no-fly"));
        mvc.perform(get("/api/areas").param("type","no-fly").param("search","fixture"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(1));
        mvc.perform(get("/api/areas").param("type","restricted")).andExpect(jsonPath("$.data.total").value(0));
        mvc.perform(put("/api/areas/"+id).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Updated\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Updated"));
        mvc.perform(delete("/api/areas/"+id)).andExpect(status().isOk());
        mvc.perform(get("/api/areas/"+id)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/areas/"+id)).andExpect(status().isNotFound());
    }
    @Test void invalidUpdateDoesNotMutateExistingRecord() throws Exception {
        int id = create();
        mvc.perform(put("/api/areas/"+id).contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Mutated\",\"type\":\"restricted\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.success").value(false));
        mvc.perform(get("/api/areas/"+id)).andExpect(jsonPath("$.data.name").value("Fixture zone"))
            .andExpect(jsonPath("$.data.type").value("no-fly"));
    }
    @Test void boundedRestrictionAndTypeTransitionRemainAvailable() throws Exception {
        int id = create();
        mvc.perform(put("/api/areas/"+id).contentType(MediaType.APPLICATION_JSON)
            .content("{\"type\":\"restricted\",\"limits\":{\"lower\":20,\"upper\":40}}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.type").value("restricted"))
            .andExpect(jsonPath("$.data.limits.lower").value(20));
    }
    @Test void missingCoordinatesAndAltitudeFieldsDoNotDefaultToZero() throws Exception {
        mvc.perform(post("/api/areas").contentType(MediaType.APPLICATION_JSON)
            .content(VALID.replace("\"lng\":-3.2,", ""))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/areas").contentType(MediaType.APPLICATION_JSON)
            .content(VALID.replace("\"lower\":0,", ""))).andExpect(status().isBadRequest());
    }
    @Test void malformedJsonAndNullVertexAreClientErrors() throws Exception {
        mvc.perform(post("/api/areas").contentType(MediaType.APPLICATION_JSON).content("{broken"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.success").value(false));
        mvc.perform(post("/api/areas").contentType(MediaType.APPLICATION_JSON)
            .content(VALID.replace("{\"lng\":-3.2,\"lat\":55.9}","null"))).andExpect(status().isBadRequest());
    }
    @Test void rejectsInvalidNameTypeAndLimits() throws Exception {
        for (String payload : new String[]{VALID.replace("Fixture zone"," "),VALID.replace("no-fly","unknown"),
                VALID.replace("\"upper\":-1","\"upper\":100"),VALID.replace("no-fly","restricted"),
                VALID.replace("\"limits\":{\"lower\":0,\"upper\":-1}","\"limits\":null")}) {
            mvc.perform(post("/api/areas").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
        }
        assertTrue(service.getAllAreas(null,null).isEmpty());
    }
    @Test void unknownUpdateReturns404() throws Exception {
        mvc.perform(put("/api/areas/999999").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"x\"}"))
            .andExpect(status().isNotFound());
    }
    @Test void originalLocalCorsOriginsRemainAllowed() throws Exception {
        mvc.perform(options("/api/areas").header("Origin","http://localhost:5173")
            .header("Access-Control-Request-Method","POST"))
            .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin","http://localhost:5173"));
    }
}
