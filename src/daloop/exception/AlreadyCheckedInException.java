package daloop.exception;

/** Thrown when a participant tries to check in twice. */
public class AlreadyCheckedInException extends DaloopException {
    public AlreadyCheckedInException(String message) {
        super(message);
    }
}
