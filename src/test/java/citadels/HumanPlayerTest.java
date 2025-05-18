package citadels;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


public class HumanPlayerTest extends TestTemplate {

    // chooseCharacterCard has been tested in AppTest

    /**
     * test generateStub()
     */
    @Test
    public void test0() {
        App app = new App("testcase1-new_game.json", instructions, results);
        HumanPlayer human = new HumanPlayer(app);
        assertNotNull(human.generateStub());
    }

    /**
     * test gainResources()
     */
    @Test
    public void test1() {
        App app = new App("testcase1-new_game.json", instructions, results);
        Collections.shuffle(app.getCardDeck(), rand);
        HumanPlayer human = new HumanPlayer(app);

        // Tests invalid inputs, command inputs, gain golds
        int goldBefore = human.getGoldTokens();
        Util.setIn(new ByteArrayInputStream("1234\ninfo King\ngolds\nexit\n".getBytes()));
        human.gainResources();
        assertEquals(2, human.getGoldTokens() - goldBefore);
        // Tests gain cards, invalid inputs and command inputs for collecting cards
        ArrayList<DistrictCard> cardsBefore = new ArrayList<>(human.getHandCards());
        Util.setIn(new ByteArrayInputStream("cards\ninvalid input\ninfo King\ncollect card invalid\ncollect card -1\ncollect card 0\ncollect card 3\ncollect card 1\nexit\n".getBytes()));
        human.gainResources();
        ArrayList<DistrictCard> cardsAfter = new ArrayList<>(human.getHandCards());
        assertEquals(1, cardsAfter.size() - cardsBefore.size());

        // Test collecting card with Observatory and Library special abilities
        human.getCityCards().add(new DistrictCard(app, new String[]{"Observatory", "1", "purple", "0", "Observatory"}));
        human.getCityCards().add(new DistrictCard(app, new String[]{"Library", "1", "purple", "0", "Observatory"}));
        cardsBefore = new ArrayList<>(human.getHandCards());
        Util.setIn(new ByteArrayInputStream("cards\nexit\n".getBytes()));
        human.gainResources();
        cardsAfter = new ArrayList<>(human.getHandCards());
        assertEquals(3, cardsAfter.size() - cardsBefore.size());

        // Other instructions/branches are tested in AppTest
    }

    /**
     * Tests useAbility
     */
    @Test
    public void test2() {
        App app = new App("testcase1-new_game.json", instructions, results);
        HumanPlayer human = new HumanPlayer(app);
        ArrayList<String> names = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            names.add("");
        }
        // Test invalid inputs and not to kill for the assassin action. (valid inputs are tested)
        human.setCharacterCard(new CharacterCard(app, "Assassin", "123", 1));
        Util.setIn(new ByteArrayInputStream("1\n-1\n9\n10\n0\nexit\n".getBytes()));
        human.useAbility(names);

        // Test invalid inputs and not to steal for the thief action. (valid inputs are tested)
        human.setCharacterCard(new CharacterCard(app, "Thief", "123", 1));
        Util.setIn(new ByteArrayInputStream("info King\n1\n2\n-1\n9\n10\n0\nexit\n".getBytes()));
        human.useAbility(names);

        // Test for King actions
        human.setCharacterCard(new CharacterCard(app, "King", "123", 1));
        Util.setIn(new ByteArrayInputStream("info King\n123\nexit\n".getBytes()));
        human.useAbility(names);
        human.getCityCards().add(new DistrictCard(app, new String[]{"card name", "1", "yellow", "0", "card ability"}));
        Util.setIn(new ByteArrayInputStream("info King\n123\nexit\n".getBytes()));
        human.useAbility(names);

        // Test for Bishop actions
        human.setCharacterCard(new CharacterCard(app, "Bishop", "123", 1));
        Util.setIn(new ByteArrayInputStream("info King\n123\nexit\n".getBytes()));
        human.useAbility(names);
        human.getCityCards().add(new DistrictCard(app, new String[]{"card name", "1", "blue", "0", "card ability"}));
        Util.setIn(new ByteArrayInputStream("info King\n123\nexit\n".getBytes()));
        human.useAbility(names);

        // Test for Warlord actions
        human.setCharacterCard(new CharacterCard(app, "Warlord", "123", 1));
        Util.setIn(new ByteArrayInputStream("info King\n123\nexit\n".getBytes()));
        human.useAbility(names);
        human.getCityCards().add(new DistrictCard(app, new String[]{"card name", "1", "red", "0", "card ability"}));
        Util.setIn(new ByteArrayInputStream("info King\n123\nexit\n".getBytes()));
        human.useAbility(names);

        // Test for Architect actions
        human.setCharacterCard(new CharacterCard(app, "Architect", "123", 1));
        Util.setIn(new ByteArrayInputStream("info King\n123\nexit\n".getBytes()));
        human.useAbility(names);
        human.getCityCards().add(new DistrictCard(app, new String[]{"card name", "1", "red", "0", "card ability"}));
        Util.setIn(new ByteArrayInputStream("info King\n123\nexit\n".getBytes()));
        human.useAbility(names);

        // All other actions are tested
    }
}
