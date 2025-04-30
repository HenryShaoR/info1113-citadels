package citadels;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CharacterCardTest extends TestTemplate {
    private App app;
    private CharacterCard card;
    private Player player;

    @BeforeEach
    public void setUp() {
        app = testWithStdIn(new String[]{"5", "t", "exit"});
        card = app.getCharacters().get(0);
        player = app.getPlayers().get(1);
        player.setCharacterCard(card);
    }

    /**
     * test {@code toString}
     */
    @Test
    public void test0() {
        assertEquals(app.getCharacters().get(0).getName() + ": " + app.getCharacters().get(0).getAbility(), app.getCharacters().get(0).toString());
    }

    /**
     * test {@code useAbility} if it is the magician
     */
    @Test
    public void test1_1() {
        // Invalid arguments
        card.setName("Magician");
        // Cannot use ability if already used it
        player.setAbilityUsed(true);
        assertFalse(card.useAbility(player, "123"));

        player.setAbilityUsed(false);
        assertFalse(card.useAbility(player, "Invalid Action"));
        assertFalse(card.useAbility(player, "swap"));
        assertFalse(card.useAbility(player, "swap 1 2 3"));
        assertFalse(card.useAbility(player, "swap abc"));
        assertFalse(card.useAbility(player, "swap 0"));
        assertFalse(card.useAbility(player, "swap 100"));
        assertFalse(card.useAbility(player, "swap 2"));

        assertFalse(card.useAbility(player, "redraw"));
        assertFalse(card.useAbility(player, "redraw abc"));
        assertFalse(card.useAbility(player, "redraw 0"));
        assertFalse(card.useAbility(player, "redraw 100"));
        // Successful usage tested in AppTest
    }

    /**
     * test {@code useAbility} if it is the Warlord
     */
    @Test
    public void test1_2() {
        app.getPlayers().get(0).setCharacterCard(card.generateStub());
        card.setName("Warlord");
        // Cannot use ability if already used it
        player.setAbilityUsed(true);
        assertFalse(card.useAbility(player, "123"));

        player.setAbilityUsed(false);
        // Invalid arguments
        assertFalse(card.useAbility(player, "Invalid Action"));
        assertFalse(card.useAbility(player, "destroy 1"));
        assertFalse(card.useAbility(player, "destroy 1 2 3"));
        assertFalse(card.useAbility(player, "destroy 100 a"));
        assertFalse(card.useAbility(player, "destroy 0 a"));
        assertFalse(card.useAbility(player, "destroy a a"));
        assertFalse(card.useAbility(player, "destroy 2 a"));
        assertFalse(card.useAbility(player, "destroy 1 -1"));
        assertFalse(card.useAbility(player, "destroy 1 100"));
        assertFalse(card.useAbility(player, "destroy 1 abc"));

        // Destroy Bishop's city
        app.getPlayers().get(0).setCharacterCard(new CharacterCard(app, "Bishop", "", 1));
        app.getPlayers().get(0).getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "purple", "1"}));
        // When Bishop is alive
        assertFalse(card.useAbility(player, "destroy 1 1"));
        // When Bishop is assassinated
        app.getPlayers().get(0).setAlive(false);
        assertTrue(card.useAbility(player, "destroy 1 1"));
        player.setAbilityUsed(false);

        // Cannot Destroy Keep
        app.getPlayers().get(0).getCityCards().add(new DistrictCard(app, new String[]{"Keep", "1", "purple", "1"}));
        assertFalse(card.useAbility(player, "destroy 1 1"));

        // Cost to destroy increased by 1 when there is a Great Wall
        player.setGoldTokens(0);
        app.getPlayers().get(0).getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "purple", "1"}));
        assertTrue(card.useAbility(player, "destroy 1 2"));  // Can destroy it when there is no Great Wall

        player.setAbilityUsed(false);
        app.getPlayers().get(0).getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "purple", "1"}));
        app.getPlayers().get(0).getCityCards().add(new DistrictCard(app, new String[]{"Great Wall", "1", "purple", "1"}));
        assertFalse(card.useAbility(player, "destroy 1 2"));  // Cannot destroy it when there is a Great Wall

    }
}
