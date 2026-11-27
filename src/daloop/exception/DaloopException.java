package daloop.exception;

/** Base class of all DALOOP custom exceptions (checked). */
public class DaloopException extends Exception {
    public DaloopException(String message) {
        super(message);
    }

    public DaloopException(String message, Throwable cause) {
        super(message, cause);
    }
}
