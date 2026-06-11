package persistance;

/**
 * Unchecked wrapper for persistence failures, so callers are not forced
 * to handle SQLException but errors still surface instead of being swallowed.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
