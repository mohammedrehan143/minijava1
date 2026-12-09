package exceptions;

/**
 * Checked custom exception thrown when an expense record has invalid data
 * such as negative/zero amounts, exceeding limits, or malformed fields.
 * Supports exception chaining via Throwable cause constructors.
 */
public class InvalidExpenseException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidExpenseException(String message) {
        super(message);
    }

    public InvalidExpenseException(String message, Throwable cause) {
        super(message, cause);
    }
}
