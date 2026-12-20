package tasktracker.exception;

public class ValidationException extends TaskTrackerException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}