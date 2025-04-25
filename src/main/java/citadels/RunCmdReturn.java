package citadels;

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
