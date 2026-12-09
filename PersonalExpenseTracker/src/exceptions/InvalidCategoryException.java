package exceptions;

/**
 * Unchecked custom exception thrown when an unrecognized or invalid
 * expense category is provided.
 */
public class InvalidCategoryException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public InvalidCategoryException(String message) {
        super(message);
    }

    public InvalidCategoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
