package daloop.exception;

/** Thrown when the same email is already registered for an event. */
public class DuplicateRegistrationException extends DaloopException {
    public DuplicateRegistrationException(String message) {
        super(message);
    }
}
