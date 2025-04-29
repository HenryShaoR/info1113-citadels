package citadels;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;


public class ComputerPlayerTest extends TestTemplate {
    /**
     * test chooseCharacterCard when {@code sdGold == 0}
     */
    @Test
    void test0() {
        App app = testWithStdIn(new String[] {"exit"});  // load tsv's into the app instance
        // Test
        ComputerPlayer player = new ComputerPlayer(app, 2);
        player.chooseCharacterCard()
    }
}
