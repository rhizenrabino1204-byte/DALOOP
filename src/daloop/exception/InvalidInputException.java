package daloop.exception;

/** Thrown when a user input or value is not acceptable. */
public class InvalidInputException extends DaloopException {
    public InvalidInputException(String message) {
        super(message);
    }
}
