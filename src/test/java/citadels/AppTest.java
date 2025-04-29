package citadels;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class AppTest {
    private ArrayList<RunCmdReturn> results;
    private ArrayList<String> instructions;
    private final int PLAYER_NUM = 6;
    private final int TOTAL_DISTRICT_CARDS = 79;
    private final InputStream systemIn = System.in;
    private final long SEED = 0;

    @BeforeEach
    public void setUp() {
        results = new ArrayList<>();
        instructions = new ArrayList<>();
    }

    public void testWithStdIn(String[] inputs) {
        Util.setIn(new ByteArrayInputStream((String.join("\n", inputs) + "\n").getBytes()));
        try {
            App.main(new String[] {String.valueOf(SEED)});
            assertTrue(true);
        } catch (ExitException e) {
            assertTrue(true);
        } finally {
            System.setIn(systemIn);
        }
    }

    /**
     * Tests creating a game and loading a game from a JSON file
     */
    @Test
    public void test0_0() {
        try {
            Util.setIn(new ByteArrayInputStream("exit\n".getBytes()));
            App.main(new String[] {});
            Util.setIn(new ByteArrayInputStream("exit\n".getBytes()));
            App.main(new String[] {"a"});
            assertTrue(true);
        } catch (ExitException e) {
            assertTrue(true);
        } finally {
            System.setIn(systemIn);
        }

        new App("testcase1-new_game.json", instructions, results, SEED);
    }

    /**
     * Test valid and invalid inputs when initialising
     */
    @Test
    public void test0_1() {
        testWithStdIn(new String[] {"6", "t", "t", "t", "exit"});
        testWithStdIn(new String[] {"6", "city", "exit"});
        testWithStdIn(new String[] {"3", "8", "100", "abc", "exit"});
        testWithStdIn(new String[] {"city", "4", "exit"});
        testWithStdIn(new String[] {"4", "build 123", "action redraw 1 2 3", "exit"});
    }

    /**
     * Tests write the current game status into a file
     */
    @Test
    public void test0_2() {
        instructions.add("save testcase0_2");
        new App("testcase2-initialised.json", instructions, results, SEED);
        File output = new File("testcase0_2.json");
        assertTrue(output.exists());
        boolean deleted = output.delete();
        if (!deleted) {
            System.out.println("Failed to delete testcase0.json");
        }

        results = new ArrayList<>();
        instructions = new ArrayList<>();
        instructions.add("save ???");
        instructions.add("load ???");
        new App("testcase2-initialised.json", instructions, results, SEED);
        assertFalse(results.get(0).isExecuted());
        assertFalse(results.get(1).isExecuted());

        // valid load
        testWithStdIn(new String[] {"load testcases/testcase1-new_game.json", "exit"});
        testWithStdIn(new String[] {"load testcases/testcase2-initialised.json", "exit"});
        // invalid loads
        testWithStdIn(new String[] {"load testcases/testcase1-new_game.json", "city", "exit"});
    }

    /**
     * Tests reading resources
     */
    @Test
    public void test0_3() {
        App app = new App("testcase0-empty.json", instructions, results, SEED);
        app.readFile("cards.tsv");
        app.readFile("characters.tsv");
        System.out.println(app.getCardDeck());
        assertEquals(TOTAL_DISTRICT_CARDS, app.getCardDeck().size());
        assertEquals(8, app.getCharacters().size());
        app.readFile("DNE.tsv");
    }

    /**
     * Test setters and getters
     */
    @Test
    public void test0_4() {
        App app = new App("testcase2-initialised.json", instructions, results, SEED);
        // Deck cards
        DistrictCard drawnCard = app.drawCard();
        assertNotNull(drawnCard);
        assertEquals(TOTAL_DISTRICT_CARDS - 4 * PLAYER_NUM - 1, app.getCardDeck().size());

        app.discardCard(drawnCard);
        assertEquals(TOTAL_DISTRICT_CARDS - 4 * PLAYER_NUM, app.getCardDeck().size());
        // Character cards
        assertEquals(8, app.getCharacters().size());
        // Destroyed cards
        DistrictCard destroyedCard1 = app.drawCard();
        DistrictCard destroyedCard2 = app.drawCard();

        assertFalse(app.isDestroyed(destroyedCard1));

        app.addDestroyed(destroyedCard1);
        app.addDestroyed(destroyedCard2);
        assertTrue(app.isDestroyed(destroyedCard1));
        assertTrue(app.isDestroyed(destroyedCard2));

        app.recoverLastDestroyed();
        assertTrue(app.isDestroyed(destroyedCard1));
        assertFalse(app.isDestroyed(destroyedCard2));
        // get players
        assertEquals(6, app.getPlayers().size());
        // setEndCondition
        app.setEndCondition(7);
    }

    /**
     * Test other trivial methods
     */
    @Test
    public void test0_5() {
        App app = new App("testcase0-empty.json", instructions, results, SEED);
        try {
            app.generateStub();
            fail();
        } catch (RuntimeException e) {
            assertTrue(true);
        }
    }

    private void test1_1Helper(App app, String input, boolean shouldExecute) {
        RunCmdReturn result = app.runCmd(input);
        assertNotNull(result);
        assertEquals(input.toLowerCase(), result.getInput());
        assertEquals(shouldExecute, result.isExecuted());
    }

    /**
     * Test run cmd
     */
    @Test
    public void test1_1() {
        App app1 = new App("testcase4-assassin's_turn.json", instructions, results, SEED);
        App app2 = new App("testcase5-computer_csp.json", instructions, results, SEED);

        // test each command

        test1_1Helper(app1, "t", true);
        test1_1Helper(app1, "end", true);
        test1_1Helper(app1, "cls", true);
        test1_1Helper(app1, "hand", true);
        test1_1Helper(app1, "gold", true);
        test1_1Helper(app1, "all", true);
        test1_1Helper(app1, "debug", true);  // turn on
        test1_1Helper(app1, "debug", true);  // turn off
        test1_1Helper(app1, "help", true);
        test1_1Helper(app1, "citadel", true);
        test1_1Helper(app1, "city", true);
        test1_1Helper(app1, "list", true);
        test1_1Helper(app1, "citadel abc", false);
        test1_1Helper(app1, "citadel 100", false);
        test1_1Helper(app1, "citadel abc", false);
        test1_1Helper(app1, "citadel 0", false);
        test1_1Helper(app1, "citadel 3", true);
        test1_1Helper(app1, "info", false);
        test1_1Helper(app1, "info king", true);
        test1_1Helper(app1, "info kINg", true);
        test1_1Helper(app1, "info asdf", false);
        test1_1Helper(app1, "info 4", false);
        test1_1Helper(app2, "action", false);
        test1_1Helper(app1, "action", true);
        test1_1Helper(app1, "action redraw 1234", false);
        test1_1Helper(app2, "build 1", false);
        test1_1Helper(app1, "build 1", true);
        test1_1Helper(app1, "build 1", false);
        test1_1Helper(app1, "build 1234", false);
        test1_1Helper(app1, "build asdf", false);
        test1_1Helper(app1, "build", false);
        test1_1Helper(app2, "card keep", false);
        test1_1Helper(app1, "card keep", false);
        test1_1Helper(app1, "card keep 1234", false);
        test1_1Helper(app1, "card 1234", false);
        test1_1Helper(app1, "card", false);
        test1_1Helper(app1, "cards", false);
        test1_1Helper(app1, "card town hall", false);
        test1_1Helper(app1, "save ???.json", false);
        test1_1Helper(app1, "load ???.json", false);
        test1_1Helper(app1, "save", false);
        test1_1Helper(app1, "load", false);
        test1_1Helper(app1, "load", false);
        test1_1Helper(app1, "asdfghjkl", false);

        CharacterCard magician = new CharacterCard(app1, "Magician", "", 1);
        app1.getCurrentCharacter().loadJSON(magician.exportJSON());
        test1_1Helper(app1, "action", true);

        CharacterCard warlord = new CharacterCard(app1, "Warlord", "", 1);
        app1.getCurrentCharacter().loadJSON(warlord.exportJSON());
        test1_1Helper(app1, "action", true);

        CharacterCard other = new CharacterCard(app1, "King", "", 1);
        app1.getCurrentCharacter().loadJSON(other.exportJSON());
        test1_1Helper(app1, "action", true);

        try {
            test1_1Helper(app1, "exit", false);
            fail();
        } catch (ExitException e) {
            assertTrue(true);
        }
    }

    /**
     * Test loading a game from phases: init, selection, turn
     */
    @Test
    public void test1_2() {
        testWithStdIn(new String[] {"load testcases/testcase1-new_game", "4", "t", "t", "exit"});
        testWithStdIn(new String[] {"load testcases/testcase3-human_CSP", "4", "Merchant", "t", "t", "t", "t", "t", "exit"});
        testWithStdIn(new String[] {"load testcases/testcase6-assassin_before_kill", "-1", "10", "1", "4", "golds", "t", "end", "exit"});
        testWithStdIn(new String[] {"load testcases/testcase7-before_resource", "hand", "golds", "abc", "t", "t", "end", "exit"});
        testWithStdIn(new String[] {"load testcases/testcase8-more_action", "gold", "build 1", "abc", "t", "t", "end", "exit"});
        // Test last turn
        testWithStdIn(new String[] {"load testcases/testcase9-winning", "debug", "end", "t", "t", "t"});
        // Test second last turn and invalid inputs outside player's character selection
        testWithStdIn(new String[] {"load testcases/testcase10-second_last_turn", "golds", "build 1", "end", "t", "t", "t", "t",
                "Magician", "t", "123", "t", "t", "t", "t", "t", "t", "golds", "build 1", "hand", "city", "end"});
        // Test new turn
        testWithStdIn(new String[] {"load testcases/testcase10-second_last_turn", "golds", "build 1", "end", "t", "t", "t", "t",
                "Magician", "t", "123", "t", "t", "t", "t", "t", "t", "golds", "hand", "city", "end", "t", "t", "t", "t", "t", "exit"});

    }

    /**
     * Test new round and phases
     */
    @Test
    public void test1_3() {
        testWithStdIn(new String[] {
                "4",
                "t",
                "action swap 1",
                "help",
                "t",
                "t",
                "t",
                "t",
                "Assassin",
                "Thief",
                "Magician",
                "King",
                "Architect",
                "Warlord",
                "Merchant",
                "Bishop",
                "t",
                "t",
                "t",
                "t",
                "exit"
        });
        // Test: assassin kills, crowed player swap, Throne Room ability, Hospital ability, Poor House ability, Park ability
        testWithStdIn(new String[] {"load testcases/testcase11-purple_card_tester", "t", "t", "t", "t", "t", "t", "2", "golds", "end", "t", "t", "t", "t", "exit"});
        // Test: assassinated without the Hospital
        testWithStdIn(new String[] {"load testcases/testcase11-purple_card_tester", "t", "t", "t", "t", "t", "t", "3", "golds", "end", "t", "t", "t", "t", "exit"});
        // Test: thief steals, the crowed player has the king card
        testWithStdIn(new String[] {"load testcases/testcase12-thief's_turn", "3", "golds", "end", "t", "t", "t", "t", "exit"});
    }
}

// gradle jar						Generate the jar file
// gradle test						Run the testcases

// Please ensure you leave comments in your testcases explaining what the testcase is testing.
// Your mark will be based off the average of branches and instructions code coverage.
// To run the testcases and generate the jacoco code coverage report: 
// gradle test jacocoTestReport
