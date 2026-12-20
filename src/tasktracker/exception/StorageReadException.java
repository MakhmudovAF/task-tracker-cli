package tasktracker.exception;

public class StorageReadException extends RepositoryException {

    public StorageReadException(String message) {
        super(message);
    }

    public StorageReadException(String message, Throwable cause) {
        super(message, cause);
    }
}