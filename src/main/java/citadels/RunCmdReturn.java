package citadels;

/**
 * A simple class to store the result of a command execution.
 * Contains information about the input command and whether it was successfully executed.
 * Used for processing user commands in the Citadels game.
 */
public class RunCmdReturn {
    private final String input;
    private final boolean executed;

    /**
     * Constructs a new RunCmdReturn with the specified input and execution status.
     *
     * @param input    The command input string
     * @param executed Whether the command was successfully executed
     */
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
