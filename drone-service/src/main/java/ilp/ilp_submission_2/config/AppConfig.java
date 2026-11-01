package ilp.ilp_submission_2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

@Configuration
public class AppConfig {

    /**
     * Provides the ILP REST service endpoint URL.
     * Reads from environment variable ILP_ENDPOINT, or uses default value.
     * Appends a trailing slash if one is absent.
     */
    @Bean
    public String ilpEndpoint(@Value("${ilp.endpoint}") String endpoint) {
        endpoint = endpoint.trim();
        if (!endpoint.endsWith("/")) {
            endpoint = endpoint + "/";
        }
        return endpoint;
    }

    @Bean
    public RestTemplate restTemplate(@Value("${dependencies.connect-timeout-ms:2000}") int connectTimeout,
                                     @Value("${dependencies.read-timeout-ms:5000}") int readTimeout) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        return new RestTemplate(factory);
    }
}
