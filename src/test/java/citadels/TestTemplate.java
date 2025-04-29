package citadels;

import org.junit.jupiter.api.BeforeEach;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestTemplate {
    protected ArrayList<RunCmdReturn> results;
    protected ArrayList<String> instructions;
    protected final int PLAYER_NUM = 6;
    protected final int TOTAL_DISTRICT_CARDS = 79;
    protected final InputStream systemIn = System.in;
    protected final long SEED = 0;
    protected final Random rand = new Random(SEED);

    public App testWithStdIn(String[] inputs) {
        Util.resetRand(SEED);
        Util.setIn(new ByteArrayInputStream((String.join("\n", inputs) + "\n").getBytes()));
        try {
            return new App();
        } catch (ExitException e) {
            return null;
        } finally {
            System.setIn(systemIn);
        }
    }

    @BeforeEach
    public void setUp() {
        results = new ArrayList<>();
        instructions = new ArrayList<>();
        Util.resetRand(SEED);
    }
}
