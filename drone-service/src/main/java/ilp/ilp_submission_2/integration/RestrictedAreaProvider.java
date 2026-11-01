package ilp.ilp_submission_2.integration;

import ilp.ilp_submission_2.client.IlpRestClient;
import ilp.ilp_submission_2.model.RestrictedArea;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Component
public class RestrictedAreaProvider {
    private final IlpRestClient ilp;
    private final RestTemplate http;
    private final String editorUrl;
    public RestrictedAreaProvider(IlpRestClient ilp, RestTemplate http,
            @Value("${area-editor.url:http://localhost:8081}") String editorUrl) {
        this.ilp = ilp;
        this.http = http;
        this.editorUrl = editorUrl.replaceAll("/+$", "") + "/api/areas";
    }
    public List<RestrictedArea> getRestrictedAreas() {
        Map<String, RestrictedArea> merged = new LinkedHashMap<>();
        try {
            List<RestrictedArea> originals = ilp.getRestrictedAreas();
            if (originals == null) throw new AreaSourceException("ILP returned no area snapshot");
            for (RestrictedArea area : originals) add(merged, AreaNormalizer.normalize(area));
            EditorAreasResponse response = http.getForObject(editorUrl, EditorAreasResponse.class);
            if (response == null || !Boolean.TRUE.equals(response.success()) || response.data() == null ||
                    response.data().areas() == null) throw new AreaSourceException("Editor returned an invalid area snapshot");
            for (var area : response.data().areas()) add(merged, EditorAreaAdapter.convert(area));
            return List.copyOf(merged.values());
        } catch (RestClientException ex) {
            throw new AreaSourceException("Restricted-area source unavailable", ex);
        }
    }
    private static void add(Map<String, RestrictedArea> merged, RestrictedArea area) {
        merged.putIfAbsent(AreaNormalizer.key(area), area);
    }
}
