package daloop.exception;

/** Thrown when saving or loading the data files fails. Wraps the original IOException. */
public class DataStorageException extends DaloopException {
    public DataStorageException(String message) {
        super(message);
    }

    public DataStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
