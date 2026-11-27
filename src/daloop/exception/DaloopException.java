package daloop.exception;

public class DaloopException extends Exception {
    public DaloopException(String message) {
        super(message);
    }

    public DaloopException(String message, Throwable cause) {
        super(message, cause);
    }
}
