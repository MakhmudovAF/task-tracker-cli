package tasktracker.exception;

public class StorageCorruptedException extends RepositoryException {

    public StorageCorruptedException(String message) {
        super(message);
    }

    public StorageCorruptedException(String message, Throwable cause) {
        super(message, cause);
    }
}