package ilp.ilp_submission_2.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ilp.ilp_submission_2.integration.AreaSourceException;
import org.springframework.web.client.RestClientException;
import java.util.Map;

/**
 * Preserves empty V2 validation responses and generic dependency-failure responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({AreaSourceException.class, RestClientException.class})
    public ResponseEntity<Map<String, String>> handleDependencyFailure(Exception ex) {
        return ResponseEntity.status(503).body(Map.of("error", "Required upstream data unavailable or invalid"));
    }

    // Binding/validation errors during DTO deserialization (@Valid / JSON shape issues)
    @ExceptionHandler({ MethodArgumentNotValidException.class, HttpMessageNotReadableException.class })
    public ResponseEntity<Void> handleBindingErrors(Exception ex) {
        return ResponseEntity.badRequest().build(); // 400, empty body
    }

    // Service-level validation (our code throws IllegalArgumentException for invalid inputs)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Void> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().build(); // 400, empty body
    }
}
