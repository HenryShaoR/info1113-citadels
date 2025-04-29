package citadels;

public class ExitException extends RuntimeException {
    public ExitException() {
        super("Exiting Game");
    }
}
