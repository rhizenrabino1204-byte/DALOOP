package daloop.exception;

/** Thrown when an event, registration, or QR code cannot be found. */
public class RecordNotFoundException extends DaloopException {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
