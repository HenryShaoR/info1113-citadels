package citadels;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerTest extends TestTemplate {
    private App app;
    private Player player;

    @BeforeEach
    public void setUp() {
        app = testWithStdIn(new String[] {"5", "t", "exit"});  // load tsv's into the app instance
        player = app.getPlayers().get(1);
    }

    /**
     * test {@code build} when the player is Architect
     */
    @Test
    public void test1_1() {
        player.setCharacterCard(new CharacterCard(app, "Architect", "123", 1));
        player.build("1");  // Architect built the first building in its turn
        player.setBuiltCount(2);
        player.build("1");  // Architect built the third building in its turn
        player.setBuiltCount(3);
        player.build("1");  // Architect failing to build the 4th building in its turn
        System.out.println(player.getBuiltCount());
    }

    /**
     * test {@code build} with invalid target num
     */
    @Test
    public void test1_2() {
        player.setCharacterCard(new CharacterCard(app, "King", "123", 1));
        player.build("abc");
        player.build("0");
        player.build(String.valueOf(player.getHandCards().size()) + 1);
    }

    /**
     * test {@code build} build duplicates
     */
    @Test
    public void test1_3() {
        // With Quarry
        player.setCharacterCard(new CharacterCard(app, "Architect", "123", 1));  // Bypass the limit of building maximum 1 in a turn
        player.getCityCards().add(new DistrictCard(app, new String[]{"Quarry", "1", "purple", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "purple", "1"}));

        player.getHandCards().clear();
        player.getHandCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "purple", "1"}));
        player.getHandCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "purple", "1"}));
        int citySizeBefore = player.getCityCards().size();
        player.build("1"); // Should allow adding the duplicated card by Quarry's ability
        int citySizeMid = player.getCityCards().size();
        player.build("1"); // Should NOT allow due to the duplicate already exists
        int citySizeAfter = player.getCityCards().size();
        assertEquals(1, citySizeMid - citySizeBefore);
        assertEquals(0, citySizeAfter - citySizeMid);

        // Without Quarry
        player.getCityCards().clear();  // Remove the Quarry
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "purple", "1"}));

        player.getHandCards().clear();
        player.getHandCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "purple", "1"}));
        citySizeBefore = player.getCityCards().size();
        player.build("1"); // Should NOT allow building duplicated districts
        citySizeAfter = player.getCityCards().size();
        assertEquals(0, citySizeAfter - citySizeBefore);
    }

    /**
     * test {@code calculateScore} with cards under museum
     */
    @Test
    public void test2_1() {
        player.setCharacterCard(new CharacterCard(app, "Architect", "123", 1));
        DistrictCard museum = new DistrictCard(app, new String[]{"Museum", "1", "purple", "1"});
        player.getCityCards().add(museum);
        int scoreBefore = player.calculateScore();
        museum.useAbility(player, "1");  // Put one card under the museum
        int scoreAfter = player.calculateScore();
        assertEquals(1, scoreAfter - scoreBefore);
    }

    /**
     * test {@code calculateScore} with University/Imperial Treasury/Map Room/Wishing Well
     */
    @Test
    public void test2_2() {
        player.setCharacterCard(new CharacterCard(app, "Architect", "123", 1));
        int score0 = player.calculateScore();
        player.getCityCards().add(new DistrictCard(app, new String[]{"University", "1", "purple", "1"}));
        int score1 = player.calculateScore();
        player.getCityCards().add(new DistrictCard(app, new String[]{"Imperial Treasury", "1", "purple", "1"}));
        int score2 = player.calculateScore();
        player.getCityCards().add(new DistrictCard(app, new String[]{"Map Room", "1", "purple", "1"}));
        int score3 = player.calculateScore();
        player.getCityCards().add(new DistrictCard(app, new String[]{"Wishing Well", "1", "purple", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        int score4 = player.calculateScore();
        assertEquals(2 + 1, score1 - score0);  //  + 1 as each card built labelled with cost 1
        assertEquals(player.getGoldTokens() + 1, score2 - score1);
        assertEquals(player.getHandCards().size() + 1, score3 - score2);
        assertEquals(3 + 2, score4 - score3);
    }

    /**
     * test {@code calculateScore} when have built each colour
     */
    @Test
    public void test2_3() {
        // Without hasHauntedCity
        player.setCharacterCard(new CharacterCard(app, "Architect", "123", 1));
        player.setGoldTokens(1000);
        player.getCityCards().clear();
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "yellow", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "purple", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "blue", "1"}));
        int scoreBefore = player.calculateScore();
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "green", "1"}));
        int scoreAfter = player.calculateScore();
        assertEquals(3 + 1, scoreAfter - scoreBefore);

        // With Haunted City, and it can be considered as another colour to complete the colours
        player.setCharacterCard(new CharacterCard(app, "Architect", "123", 1));
        player.setGoldTokens(1000);
        player.getCityCards().clear();
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "yellow", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "purple", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "blue", "1"}));
        scoreBefore = player.calculateScore();
        player.getCityCards().add(new DistrictCard(app, new String[]{"Haunted City", "1", "purple", "1"}));
        scoreAfter = player.calculateScore();
        assertEquals(3 + 1, scoreAfter - scoreBefore);
        // With Haunted City, but it can be considered as another colour to complete the colours
        player.setCharacterCard(new CharacterCard(app, "Architect", "123", 1));
        player.setGoldTokens(1000);
        player.getCityCards().clear();
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "yellow", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "blue", "1"}));
        scoreBefore = player.calculateScore();
        player.getCityCards().add(new DistrictCard(app, new String[]{"Haunted City", "1", "purple", "1"}));
        scoreAfter = player.calculateScore();
        assertEquals(1, scoreAfter - scoreBefore);
    }

    /**
     * test {@code destroyCard} when the target is the Bell Tower (Other cases are tested elsewhere)
     */
    @Test
    public void test3() {
        player.setCharacterCard(new CharacterCard(app, "Warlord", "123", 1));
        player.setGoldTokens(1000);
        DistrictCard bellTower = new DistrictCard(app, new String[]{"Bell Tower", "1", "purple", "1"});
        player.destroyCard(bellTower, false);
        bellTower.setAbilityUsed(true);
        player.destroyCard(bellTower, false);
    }

    /**
     * test {@code gainExtraCoinsFromCard} when have built School Of Magic (Other cases are tested elsewhere)
     */
    @Test
    public void test4() {
        player.setCharacterCard(new CharacterCard(app, "Warlord", "123", 1));
        player.getCityCards().add(new DistrictCard(app, new String[]{"School Of Magic", "1", "purple", "1"}));
        assertEquals(1, player.gainExtraCoinsFromCard("Any Colours"));
    }

    /**
     * test {@code notDuplicated} when there are no duplicates (Other cases are tested elsewhere)
     */
    @Test
    public void test5() {
        player.setCharacterCard(new CharacterCard(app, "Warlord", "123", 1));
        player.getCityCards().add(new DistrictCard(app, new String[]{"School Of Magic", "1", "purple", "1"}));
        assertFalse(player.notDuplicated(new DistrictCard(app, new String[]{"School Of Magic", "1", "purple", "1"})));
    }

    /**
     * test {@code verifyFirstCity} when someone has already completed the city (Other cases are tested elsewhere)
     */
    @Test
    public void test6() {
        for (int i = 0; i < 8; i++) {
            player.getCityCards().add(new DistrictCard(app, new String[]{"School Of Magic", "1", "purple", "1"}));
        }
        player.verifyFirstCity();
        assertTrue(player.exportJSON().getBoolean("firstCity"));
        for (int i = 0; i < 8; i++) {
            app.getPlayers().get(0).getCityCards().add(new DistrictCard(app, new String[]{"School Of Magic", "1", "purple", "1"}));
        }
        player.verifyFirstCity();
        assertFalse(player.exportJSON().getBoolean("firstCity"));
    }
}
