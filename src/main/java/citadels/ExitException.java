package citadels;

/**
 * Custom runtime exception used to signal game exit conditions.
 * This exception is thrown when the user enters "exit" or "quit" commands.
 */
public class ExitException extends RuntimeException {
    /**
     * Constructs a new ExitException with a predefined message "Exiting Game".
     */
    public ExitException() {
        super("Exiting Game");
    }
}
