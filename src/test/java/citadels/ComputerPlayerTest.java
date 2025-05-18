package citadels;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class ComputerPlayerTest extends TestTemplate {
    private App app;
    private Player player;

    @BeforeEach
    public void setUp() {
        app = testWithStdIn(new String[]{"5", "t", "exit"});  // load tsv's into the app instance
        player = app.getPlayers().get(1);
    }

    /**
     * test chooseCharacterCard when {@code sdGold == 0}
     */
    @Test
    public void test1_0() {
        player.chooseCharacterCard(app.getCharacters(), new ArrayList<>());
        for (Player p : app.getPlayers()) {
            System.out.println(p.getGoldTokens());
        }
    }

    /**
     * test chooseCharacterCard when the city is almost built but Bishop is taken.
     */
    @Test
    public void test1_1() {
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        app.getCharacters().remove(4);  // Bishop is at the 5th position of character.tsv
        player.chooseCharacterCard(app.getCharacters(), new ArrayList<>());
    }

    /**
     * test chooseCharacterCard when the player has a lot of gold to spend
     */
    @Test
    public void test1_2() {
        player.addGoldTokens(1000);
        // when all characters are available (choose Architect)
        int selectedIndex = player.chooseCharacterCard(app.getCharacters(), new ArrayList<>());
        assertEquals(6, selectedIndex);
        app.getCharacters().remove(selectedIndex);
        // when only Architect is not available (choose character based on other criteria)
        player.chooseCharacterCard(app.getCharacters(), new ArrayList<>());
    }

    public void test1_3Helper(App app, int addGoldCount, int addCardCount) {
        for (Player p : app.getPlayers()) {
            if (p.getPlayerNum() != 2) {
                p.addGoldTokens(addGoldCount);
                for (int i = 0; i < addCardCount; i++) {
                    p.addCard(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
                }
            }
        }
    }

    /**
     * test when {@code goldSdDiff < citySizeSdDiff < 0} but Warlord, Assassin are both chosen
     */
    @Test
    public void test1_3() {
        test1_3Helper(app, 1, 4);
        app.getCharacters().remove(7);  // remove warlord
        app.getCharacters().remove(0);  // remove assassin
        // when all other characters are available (choose Thief)
        int selectedIndex = player.chooseCharacterCard(app.getCharacters(), new ArrayList<>());
        assertEquals(0, selectedIndex);  // assassin is removed, thief becomes the new character at index 0
        app.getCharacters().remove(selectedIndex);
        // when thief is also not available (choose character based on other criteria)
        player.chooseCharacterCard(app.getCharacters(), new ArrayList<>());
    }

    /**
     * test when {@code goldSdDiff < citySizeSdDiff < 0} and Warlord, Assassin are not chosen
     */
    @Test
    public void test1_4() {
        test1_3Helper(app, 1, 4);
        CharacterCard warlord = app.getCharacters().remove(7);  // remove warlord

        int selectedIndex = player.chooseCharacterCard(app.getCharacters(), new ArrayList<>());
        assertEquals(0, selectedIndex);  // should choose assassin (index 0)

        app.getCharacters().remove(0);  // remove assassin
        app.getCharacters().add(warlord);  // put warlord back (at index 6)

        selectedIndex = player.chooseCharacterCard(app.getCharacters(), new ArrayList<>());
        assertEquals(6, selectedIndex);  // should choose warlord (index 6)
    }

    /**
     * test {@code gainResources()} when the player's gold count is between the lower and upper threshold
     */
    @Test
    public void test2_0() {
        player.setCharacterCard(new CharacterCard(app, "King", "123", 1));
        player.addGoldTokens(3);

        player.gainResources();
        player.gainResources();  // Test when rand.nextBoolean evaluate to both true and false
    }

    /**
     * test {@code gainResources()} when the player has built Observatory and/or Library or none of them
     */
    @Test
    public void test2_1() {
        player.setCharacterCard(new CharacterCard(app, "King", "123", 1));
        player.addGoldTokens(1000);  // ensure the player won't choose golds

        // When the player only built the Observatory.
        player.getCityCards().add(new DistrictCard(app, new String[]{"Observatory", "1", "purple", "1"}));
        player.gainResources();
        player.gainResources();
        player.gainResources();
        player.gainResources();  // Keep call the function to ensure that each one of the three cards is the best card at some point.
        // When the player also has the Library card
        player.getCityCards().add(new DistrictCard(app, new String[]{"Library", "1", "purple", "1"}));
        int cardCountBefore = player.getHandCards().size();
        player.gainResources();  // Should keep all 3
        int cardCountAfter = player.getHandCards().size();
        assertEquals(3, cardCountAfter - cardCountBefore);
        // When the player only built the Library
        player.getCityCards().remove(0);  // remove the Observatory.
        cardCountBefore = player.getHandCards().size();
        player.gainResources();  // Should keep both
        cardCountAfter = player.getHandCards().size();
        assertEquals(2, cardCountAfter - cardCountBefore);
        // When the player built none of them
        player.getCityCards().remove(0);  // remove the Library.
        player.gainResources();
        player.gainResources();  // Keep call the function to ensure that either card is the best card at some point.
    }

    /**
     * test {@code useAbility} when the player is the warlord and has built some red districts
     */
    @Test
    public void test3_1() {
        player.setCharacterCard(new CharacterCard(app, "Warlord", "123", 1));
        player.getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        // The cases where other characters use their special abilities are tested in AppTest
        player.useAbility(new ArrayList<>());
    }

    /**
     * test {@code useAbility} when the player is the assassin
     */
    @Test
    public void test3_2() {
        player.setCharacterCard(new CharacterCard(app, "Assassin", "123", 1));
        player.getFaceUpCharactersNames().addAll(Arrays.asList("Assassin", "Thief", "Architect", "Warlord", "Merchant"));
        player.useAbility(new ArrayList<>(Arrays.asList("Assassin", "Thief", "Magician", "Bishop", "King", "Architect", "Warlord", "Merchant")));
    }

    /**
     * test {@code useAbility} when the player is the thief
     */
    @Test
    public void test3_3() {
        player.setCharacterCard(new CharacterCard(app, "Thief", "123", 1));
        player.getFaceUpCharactersNames().addAll(Arrays.asList("Assassin", "Thief", "Bishop", "King", "Architect", "Warlord", "Merchant"));
        player.useAbility(new ArrayList<>(Arrays.asList("Assassin", "Thief", "Magician", "Bishop", "King", "Architect", "Warlord", "Merchant")));
    }

    /**
     * test {@code moreActions} when the player is magician
     */
    @Test
    public void test4_1() {
        // Simulate uneven resource distribution.
        app.getPlayers().get(4).getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "5"}));
        app.getPlayers().get(0).addGoldTokens(2);
        app.getPlayers().get(2).addGoldTokens(3);
        app.getPlayers().get(3).addGoldTokens(3);
        player.setCharacterCard(new CharacterCard(app, "Magician", "123", 1));
        // if the proportion of bad cards exceeds the threshold, swap with another player
        player.getHandCards().clear();  // ensure 100% of hand cards are considered bad
        player.getHandCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        player.moreActions();
        // if no bad cards are in the hand, do not use the special ability
        player.getHandCards().clear();  // ensure no bad cards
        player.moreActions();
        // Redraw actions are tested in AppTest
    }

    /**
     * test {@code moreActions} when the player is warlord
     */
    @Test
    public void test4_2() {
        // Simulate an alive and assassinated Bishop
        app.getPlayers().get(0).setCharacterCard(new CharacterCard(app, "Bishop", "123", 1));
        app.getPlayers().get(2).setCharacterCard(new CharacterCard(app, "Bishop", "123", 1));
        app.getPlayers().get(2).setAlive(false);

        // Let the assassinated Bishop to have built the most districts in the city
        app.getPlayers().get(2).getCityCards().add(new DistrictCard(app, new String[]{"Keep", "1", "purple", "2"}));
        // Added "worth 8 points" in the description to simulate some other purple cards
        app.getPlayers().get(2).getCityCards().add(new DistrictCard(app, new String[]{"Great Wall", "1", "purple", "3", "worth 8 points"}));

        // Deal character cards to other players
        app.getPlayers().get(3).setCharacterCard(new CharacterCard(app, "King", "123", 1));
        app.getPlayers().get(4).setCharacterCard(new CharacterCard(app, "King", "123", 1));


        player.setCharacterCard(new CharacterCard(app, "Warlord", "123", 1));
        // The warlord should have 2 golds. Since it cannot destroy the Keep,
        // the great wall increases the cost of destroying it from (3-1=2) to (3-1+1=3);
        // it should not destroy anything
        player.moreActions();

        // Test when the warlord has something to destroy
        app.getPlayers().get(2).getCityCards().add(new DistrictCard(app, new String[]{"Watchtower", "1", "red", "1"}));
        player.moreActions();
    }

    /**
     * test {@code moreActions} to build things when the player has built Factory
     */
    @Test
    public void test4_3() {
        // Simulate an alive and assassinated Bishop
        player.setCharacterCard(new CharacterCard(app, "Bishop", "123", 1));
        app.getPlayers().get(1).getCityCards().add(new DistrictCard(app, new String[]{"Factory", "1", "purple", "2"}));
        player.moreActions();
        // The cases where the player does not have a Factory card or is Architect are tested in AppTest
    }

    /**
     * test {@code keepCard1} when the player is Bishop/Merchant/Architect
     */
    @Test
    public void test5() {
        DistrictCard card1 = new DistrictCard(app, new String[]{"Watchtower", "1", "red", "2"});
        DistrictCard card2 = new DistrictCard(app, new String[]{"Factory", "1", "green", "2"});
        player.setCharacterCard(new CharacterCard(app, "Bishop", "123", 1));
        ((ComputerPlayer) player).keepCard1(card1, card2);
        player.setCharacterCard(new CharacterCard(app, "Merchant", "123", 1));
        ((ComputerPlayer) player).keepCard1(card1, card2);
        player.setCharacterCard(new CharacterCard(app, "Architect", "123", 1));
        ((ComputerPlayer) player).keepCard1(card1, card2);
        // Other characters
        player.setCharacterCard(new CharacterCard(app, "Assassin", "123", 1));
        ((ComputerPlayer) player).keepCard1(card1, card2);

        // When the two cards cost differently
        card1 = new DistrictCard(app, new String[]{"Watchtower", "1", "red", "2"});
        card2 = new DistrictCard(app, new String[]{"Factory", "1", "red", "3"});
        ((ComputerPlayer) player).keepCard1(card1, card2);
        ((ComputerPlayer) player).keepCard1(card2, card1);  // vice versa
    }
}
