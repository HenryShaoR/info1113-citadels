package citadels;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DistrictCardTest extends TestTemplate{
    private App app;
    private DistrictCard card;
    private Player player;

    @BeforeEach
    public void setUp() {
        app = testWithStdIn(new String[]{"5", "t", "exit"});
        card = new DistrictCard(app, new String[] {"", "1", "", "1"});
        player = app.getPlayers().get(1);
    }

    /**
     * test {@code useAbility} when the ability is already used
     */
    @Test
    public void test1_0() {
        card.setAbilityUsed(true);
        assertFalse(card.useAbility(player, ""));
    }

    /**
     * test {@code useAbility} when the card is one of Haunted City, Dragon Gate, University, Imperial Treasury, Map Room, Wishing Well
     * or the card is Observatory or Library
     * or Quarry
     * or Poor House
     * or Factory
     * or Park
     * or Hospital
     * or Throne Room
     * or other cards rather than purple
     */
    @Test
    public void test1_1() {
        card.setName("Haunted City");
        assertFalse(card.useAbility(player, ""));
        card.setName("Dragon Gate");
        assertFalse(card.useAbility(player, ""));
        card.setName("University");
        assertFalse(card.useAbility(player, ""));
        card.setName("Imperial Treasury");
        assertFalse(card.useAbility(player, ""));
        card.setName("Map Room");
        assertFalse(card.useAbility(player, ""));
        card.setName("Wishing Well");
        assertFalse(card.useAbility(player, ""));
        card.setName("Observatory");
        assertFalse(card.useAbility(player, ""));
        card.setName("Library");
        assertFalse(card.useAbility(player, ""));
        card.setName("Quarry");
        assertFalse(card.useAbility(player, ""));
        card.setName("Poor House");
        assertFalse(card.useAbility(player, ""));
        card.setName("Factory");
        assertFalse(card.useAbility(player, ""));
        card.setName("Park");
        assertFalse(card.useAbility(player, ""));
        card.setName("Hospital");
        assertFalse(card.useAbility(player, ""));
        card.setName("Throne Room");
        assertFalse(card.useAbility(player, ""));
        card.setName("Watchtower");
        assertFalse(card.useAbility(player, ""));
    }

    /**
     * test {@code useAbility} when the card is Laboratory
     */
    @Test
    public void test1_2() {
        card.setName("Laboratory");
        assertTrue(card.useAbility(player, "help"));
        assertTrue(card.useAbility(player, "?"));
        // Invalid param
        assertFalse(card.useAbility(player, "abc"));
        assertFalse(card.useAbility(player, "1 1"));
        assertFalse(card.useAbility(player, "0"));
        assertFalse(card.useAbility(player, "100"));
        // Valid
        assertTrue(card.useAbility(player, "1"));
    }

    /**
     * test {@code useAbility} when the card is Smithy
     */
    @Test
    public void test1_3() {
        card.setName("Smithy");
        assertTrue(card.useAbility(player, "help"));
        assertTrue(card.useAbility(player, "?"));
        // Don't have enough gold to afford the usage
        player.setGoldTokens(0);
        assertFalse(card.useAbility(player, ""));
        // Have enough gold to afford the usage
        player.setGoldTokens(4);
        assertTrue(card.useAbility(player, ""));
    }

    /**
     * test {@code useAbility} when the card is Graveyard
     */
    @Test
    public void test1_4() {
        card.setName("Graveyard");
        assertTrue(card.useAbility(player, "help"));
        assertTrue(card.useAbility(player, "?"));
        // Cannot perform when the player is warlord
        player.setCharacterCard(new CharacterCard(app, "Warlord", "", 1));
        assertFalse(card.useAbility(player, ""));
        // Cannot afford
        player.getCharacterCard().setName("King");
        player.setGoldTokens(0);
        assertFalse(card.useAbility(player, ""));
        // Nothing is destroyed yet
        player.setGoldTokens(10);
        assertFalse(card.useAbility(player, ""));
        // Valid
        player.destroyCard(card.generateStub(), true);
        assertTrue(card.useAbility(player, ""));
    }

    /**
     * test {@code useAbility} when the card is Lighthouse
     */
    @Test
    public void test1_5() {
        card.setName("Lighthouse");
        assertTrue(card.useAbility(player, "help"));
        assertTrue(card.useAbility(player, "?"));
        // Invalid inputs and a valid input
        Util.setIn(new ByteArrayInputStream("abc\n0\n1000\n10\n".getBytes()));
        assertTrue(card.useAbility(player, ""));
    }

    /**
     * test {@code useAbility} when the card is Armory
     */
    @Test
    public void test1_6() {
        card.setName("Armory");
        assertTrue(card.useAbility(player, "help"));
        assertTrue(card.useAbility(player, "?"));
        // Invalid arguments
        assertFalse(card.useAbility(player, "1"));
        assertFalse(card.useAbility(player, "1 2 3"));
        assertFalse(card.useAbility(player, "abc"));
        assertFalse(card.useAbility(player, "0 1"));
        assertFalse(card.useAbility(player, "100 1"));
        assertFalse(card.useAbility(player, player.getPlayerNum() + " 1"));
        assertFalse(card.useAbility(player, "1 0"));
        assertFalse(card.useAbility(player, "1 100"));
        // Valid
        app.getPlayers().get(0).getCityCards().add(card.generateStub());
        assertTrue(card.useAbility(player, "1 1"));
    }

    /**
     * test {@code useAbility} when the card is Museum
     */
    @Test
    public void test1_7() {
        card.setName("Museum");
        assertTrue(card.useAbility(player, "help"));
        assertTrue(card.useAbility(player, "?"));
        // Invalid arguments
        assertFalse(card.useAbility(player, "0"));
        assertFalse(card.useAbility(player, "100"));
        assertFalse(card.useAbility(player, "abc"));
        // Valid tested in AppTest
    }

    /**
     * test {@code useAbility} when the card is Museum
     */
    @Test
    public void test1_9() {
        card.setName("Bell Tower");
        assertTrue(card.useAbility(player, "help"));
        assertTrue(card.useAbility(player, "?"));

        assertTrue(card.useAbility(player, ""));
    }
}
