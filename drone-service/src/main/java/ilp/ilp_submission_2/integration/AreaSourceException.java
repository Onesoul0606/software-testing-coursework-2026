package ilp.ilp_submission_2.integration;

/** Integration dependency failure: never substitute an empty restriction list. */
public class AreaSourceException extends RuntimeException {
    public AreaSourceException(String message) { super(message); }
    public AreaSourceException(String message, Throwable cause) { super(message, cause); }
}
