package ilp.ilp_submission_3;

import ilp.ilp_submission_3.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import static org.junit.jupiter.api.Assertions.*;

/** Final preparation checks for binding and unexpected-error responses. */
class ErrorResponseBaselineTests {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test void unexpectedFailureDoesNotExposeExceptionDetails() {
        var response = handler.handleGenericException(new RuntimeException("sensitive internal detail"));
        assertEquals(500, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertEquals("An unexpected error occurred", response.getBody().getError());
    }

    @Test void malformedInputDoesNotEchoBindingDetails() {
        var response = handler.handleBindingError(new HttpMessageNotReadableException(
            "sensitive input detail", new MockHttpInputMessage(new byte[0])));
        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Invalid request body or parameter", response.getBody().getError());
    }
}
