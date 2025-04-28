package citadels;

/**
 * A simple class to store the input and whether the command was executed.
 */
public class RunCmdReturn {
    private final String input;
    private final boolean executed;

    public RunCmdReturn(String input, boolean executed) {
        this.input = input;
        this.executed = executed;
    }

    public String getInput() {
        return input;
    }

    public boolean isExecuted() {
        return executed;
    }
}
