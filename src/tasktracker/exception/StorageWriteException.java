package tasktracker.exception;

public class StorageWriteException extends RepositoryException {

    public StorageWriteException(String message) {
        super(message);
    }

    public StorageWriteException(String message, Throwable cause) {
        super(message, cause);
    }
}