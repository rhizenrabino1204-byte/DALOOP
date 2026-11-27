package daloop.exception;

/** Thrown when an event has no more available seats. */
public class EventFullException extends DaloopException {
    public EventFullException(String message) {
        super(message);
    }
}
