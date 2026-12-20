package tasktracker.exception;

public abstract class TaskTrackerException extends RuntimeException {

    protected TaskTrackerException(String message) {
        super(message);
    }

    protected TaskTrackerException(String message, Throwable cause) {
        super(message, cause);
    }
}