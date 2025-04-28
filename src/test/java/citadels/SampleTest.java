package citadels;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.omg.SendingContext.RunTime;
import processing.data.JSONObject;

import java.io.File;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class SampleTest {
    private ArrayList<RunCmdReturn> results;
    private ArrayList<String> instructions;
    private final int PLAYER_NUM = 6;
    private final int TOTAL_DISTRICT_CARDS = 79;


    @BeforeEach
    public void setUp() {
        results = new ArrayList<>();
        instructions = new ArrayList<>();
    }

    /**
     * Tests creating a game from reading a JSON file
     */
    @Test
    public void test0_1() {
        new App("testcase1-new_game.json", instructions, results);
    }

    /**
     * Tests write the current game status into a file
     */
    @Test
    public void test0_2() {
        instructions.add("save testcase0_2");
        new App("testcase2-initialised.json", instructions, results);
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
        new App("testcase2-initialised.json", instructions, results);
        assertFalse(results.get(0).isExecuted());
        assertFalse(results.get(1).isExecuted());
    }

    /**
     * Tests reading resources
     */
    @Test
    public void test0_3() {
        App app = new App("testcase0-empty.json", instructions, results);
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
        App app = new App("testcase2-initialised.json", instructions, results);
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
        App app = new App("testcase0-empty.json", instructions, results);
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
        App app1 = new App("testcase4-assassin's_turn.json", instructions, results);
        App app2 = new App("testcase5-computer_csp.json", instructions, results);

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
        test1_1Helper(app1, "card town hall", false);
        test1_1Helper(app1, "save ???.json", false);
        test1_1Helper(app1, "load ???.json", false);
        test1_1Helper(app1, "save", false);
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
    }
}

// gradle jar						Generate the jar file
// gradle test						Run the testcases

// Please ensure you leave comments in your testcases explaining what the testcase is testing.
// Your mark will be based off the average of branches and instructions code coverage.
// To run the testcases and generate the jacoco code coverage report: 
// gradle test jacocoTestReport
