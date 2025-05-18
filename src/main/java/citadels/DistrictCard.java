package citadels;

import processing.data.JSONObject;

import java.util.Collections;
import java.util.EmptyStackException;
import java.util.LinkedList;

import static citadels.Util.*;

/**
 * Represents a district card in the Citadels game.
 * District cards are used to build districts in players' cities and may have special abilities.
 * Each district has a colour, cost, and potentially a special ability that can be used during the game.
 */
public class DistrictCard extends Card {
    private String colour;
    private int cost;
    private int cardCountUnderMuseum = 0;
    private boolean abilityUsed = false;

    /**
     * Constructs a new district card with the specified properties.
     *
     * @param app  The main game application instance
     * @param args Array containing card properties in the order: [name, quantity(unused), colour, cost, ability(optional)]
     */
    public DistrictCard(App app, String[] args) {
        super(app, args[0], (args.length == 5) ? args[4] : "(This district has no special ability.)");
        this.colour = args[2];
        this.cost = Integer.parseInt(args[3]);
    }

    /* Abstract Methods Implementations */

    /**
     * Returns a string representation of the district card.
     *
     * @return A string in the format "name [colourCost]"
     */
    @Override
    public String toString() {
        return String.format("%s [%s%d]", getName(), colour, cost);
    }

    /**
     * Executes the special ability of the district card.
     *
     * @param player The player who is using the ability
     * @param param  Parameters specifying how to use the ability
     * @return true if the ability was successfully used, false otherwise
     */
    @Override
    public boolean useAbility(Player player, String param) {
        int cardNum, playerNum;
        DistrictCard targetCard;
        Player targetPlayer;

        if (abilityUsed) {
            println("You cannot use the special ability of %s again.", getName());
            return false;
        }

        switch (getName()) {
            case "Haunted City":
            case "Dragon Gate":
            case "University":
            case "Imperial Treasury":
            case "Map Room":
            case "Wishing Well":
                println("The special ability will automatically apply at the end of the game");
                return false;
            case "Keep":
            case "Great Wall":
                println("The special ability will automatically apply when the Warlord tries to destroy your city.");
                return false;
            case "Laboratory":
                if (param.equalsIgnoreCase("help") || param.equals("?")) {
                    println("Use 'card %s <card number>' to use the special ability of %s.", getName(), getName());
                    println(getAbility());
                    return true;
                }
                try {
                    cardNum = Integer.parseInt(param);
                    if (cardNum < 1 || cardNum > player.getHandCards().size()) {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException e) {
                    println("Invalid card number. Expected a number between 1 and %d, Got %s.", player.getHandCards().size(), param);
                    return false;
                }
                DistrictCard removed = player.getHandCards().remove(cardNum - 1);
                app.discardCard(removed);
                player.addGoldTokens(1);
                abilityUsed = true;
                println("Player %d used %s's special ability: discarded 1 card to exchange 1 gold token.", player.getPlayerNum(), getName());
                return true;
            case "Smithy":
                if (param.equalsIgnoreCase("help") || param.equals("?")) {
                    println("Use 'card %s' to use the special ability of %s.", getName(), getName());
                    println(getAbility());
                    return true;
                }
                if (player.getGoldTokens() < 2) {
                    println("You don't have enough gold tokens to use %s's special ability. Needs 2, you have %d.", getName(), player.getGoldTokens());
                    return false;
                }
                player.addGoldTokens(-2);
                for (int i = 0; i < 3; i++) {
                    player.getHandCards().add(app.drawCard());
                }
                println("Player %d used %s's special ability: exchanged 2 gold tokens for 3 cards.", player.getPlayerNum(), getName());
                abilityUsed = true;
                return true;
            case "Observatory":
            case "Library":
                println("The special ability will automatically apply when you draw cards.");
                return false;
            case "Graveyard":
                if (param.equalsIgnoreCase("help") || param.equals("?")) {
                    println("Use 'card %s' to use the special ability of %s.", getName(), getName());
                    println(getAbility());
                    return true;
                }
                if (player.getCharacterCard().getName().equals("Warlord")) {
                    println("You cannot use %s's special ability when you are the Warlord.", getName());
                    return false;
                }
                if (player.getGoldTokens() < 1) {
                    println("You don't have enough gold tokens to use %s's special ability. Needs 1, you have %d.", getName(), player.getGoldTokens());
                    return false;
                }
                DistrictCard recoveredCard;
                try {
                    recoveredCard = app.recoverLastDestroyed();
                } catch (EmptyStackException e) {
                    println("Warlord hasn't destroyed any districts yet. Fail to execute the special ability.");
                    return false;
                }
                player.addGoldTokens(-1);
                player.addCard(recoveredCard);
                println("Player %d used %s's special ability: use 1 gold token to take the destroyed district.", player.getPlayerNum(), getName());
                abilityUsed = true;
                return true;
            case "Lighthouse":
                if (param.equalsIgnoreCase("help") || param.equals("?")) {
                    println("Use 'card %s' to use the special ability of %s.", getName(), getName());
                    println(getAbility());
                    return true;
                }
                LinkedList<DistrictCard> cards = app.getCardDeck();
                for (int i = 0; i < cards.size(); i++) {
                    println("%d. %s, cost: %d", i + 1, cards.get(i).toString(), cards.get(i).getCost());
                }
                while (true) {
                    String input = input("Choose a card to draw [1, %d]:\n> ", cards.size());
                    try {
                        cardNum = Integer.parseInt(input);
                        if (cardNum < 1 || cardNum > cards.size()) {
                            throw new NumberFormatException();
                        }
                        break;
                    } catch (NumberFormatException e) {
                        // Handled on the next line
                    }
                    println("Invalid card number. Expected a number between 1 and %d, Got %s.", cards.size(), input);
                }
                player.addCard(cards.remove(cardNum - 1));
                Collections.shuffle(cards, getRand());
                println("Player %d used %s's special ability: take 1 card from the deck and shuffle the remaining cards.", player.getPlayerNum(), getName());
                abilityUsed = true;
                return true;
            case "Armory":
                if (param.equalsIgnoreCase("help") || param.equals("?")) {
                    println("Use 'card %s <player number> <card number>' to use the special ability of %s.", getName(), getName());
                    println(getAbility());
                    return true;
                }
                String[] params = param.split(" ");
                if (params.length != 2) {
                    println("Incorrect parameters count. Expect 4, Got %d", params.length + 2);
                    return false;
                }
                try {
                    playerNum = Integer.parseInt(params[0]);
                    if (playerNum < 1 || playerNum > app.getPlayers().size()) {
                        throw new NumberFormatException();
                    }
                    if (playerNum == player.getPlayerNum()) {
                        println("You cannot destroy your own city.");
                        return false;
                    }
                    targetPlayer = app.getPlayers().get(playerNum - 1);
                } catch (NumberFormatException e) {
                    println("Invalid player number input. Expect [1, %d], Got %s", app.getPlayers().size(), params[0]);
                    return false;
                }

                try {
                    cardNum = Integer.parseInt(params[1]);
                    if (cardNum < 1 || cardNum > targetPlayer.getCityCards().size()) {
                        throw new NumberFormatException();
                    }
                    targetCard = targetPlayer.getCityCards().get(cardNum - 1);
                } catch (NumberFormatException e) {
                    println("Invalid card number input. Expect [1, %d], Got %s", targetPlayer.getCityCards().size(), params[1]);
                    return false;
                }
                targetPlayer.destroyCard(targetCard, false);
                player.destroyCard(this, false);
                println("Player %d used %s's special ability: destroyed Armory to destroy Player %d's %s card in their city.", player.getPlayerNum(), getName(), playerNum, targetCard.getName());
                abilityUsed = true;
                return true;
            case "Museum":
                if (param.equalsIgnoreCase("help") || param.equals("?")) {
                    println("Use 'card %s <card number>' to use the special ability of %s.", getName(), getName());
                    println(getAbility());
                    return true;
                }
                try {
                    cardNum = Integer.parseInt(param);
                    if (cardNum < 1 || cardNum > player.getHandCards().size()) {
                        throw new NumberFormatException();
                    }
                    targetCard = player.getHandCards().get(cardNum - 1);
                } catch (NumberFormatException e) {
                    println("Invalid player number input. Expect [1, %d], Got %s", app.getPlayers().size(), param);
                    return false;
                }
                cardCountUnderMuseum++;
                player.destroyCard(targetCard, false);
                println("Player %d used %s's special ability: place one district card from the hand face down under the museum.", player.getPlayerNum(), getName());
                return true;
            case "Quarry":
                println("The special ability will automatically apply when you build a duplicate city.");
                return false;
            case "Poor House":
                println("The special ability will automatically apply when you have no gold at the end of your turn.");
                return false;
            case "Bell Tower":
                if (param.equalsIgnoreCase("help") || param.equals("?")) {
                    println("Use 'card %s' to use the special ability of %s.", getName(), getName());
                    println(getAbility());
                    return true;
                }
                app.setEndCondition(7);
                println("Player %d used %s's special ability: the game will end when the first player reaches 7 cards.", player.getPlayerNum(), getName());
                abilityUsed = true;
                return true;
            case "Factory":
                println("The special ability will automatically apply when you build another purple district.");
                return false;
            case "Park":
                println("The special ability will automatically apply when you have no cards in your hand at the end of your turn.");
                return false;
            case "Hospital":
                println("The special ability will automatically apply when you are assassinated.");
                return false;
            case "Throne Room":
                println("The special ability will automatically apply when the Crown switches players.");
                return false;
            default:
                println("The %s Card %s does not have any special ability.", getColour(), getName());
                return false;
        }
    }

    /**
     * Exports the district card's state to a JSON object.
     *
     * @return JSONObject containing the serialized state of the district card
     */
    @Override
    public JSONObject exportJSON() {
        JSONObject card = new JSONObject();

        card.setString("name", getName());
        card.setString("ability", getAbility());

        card.setString("colour", colour);
        card.setInt("cost", cost);
        card.setInt("cardCountUnderMuseum", cardCountUnderMuseum);
        card.setBoolean("abilityUsed", abilityUsed);

        return card;
    }

    /**
     * Loads the district card's state from a JSON object.
     *
     * @param obj JSONObject containing the state to load
     */
    @Override
    public void loadJSON(JSONObject obj) {
        setAbility(obj.getString("ability"));
        setName(obj.getString("name"));

        colour = obj.getString("colour");
        cost = obj.getInt("cost");
        cardCountUnderMuseum = obj.getInt("cardCountUnderMuseum");
        abilityUsed = obj.getBoolean("abilityUsed");
    }

    /**
     * Generates a stub instance of a district card.
     *
     * @return A new DistrictCard instance with default values
     */
    @Override
    public DistrictCard generateStub() {
        return new DistrictCard(app, new String[]{"", "", "", "0"});
    }

    /* Getters and Helpers */

    public String getColour() {
        return colour;
    }

    public int getCost() {
        return cost;
    }

    /**
     * Compares this district's color priority with another district.
     * Used for sorting districts by color according to game rules.
     *
     * @param other The other district card to compare with
     * @return true if this district's color has higher priority than the other district's color
     */
    public boolean betterColourThan(DistrictCard other) {
        if (colour.equals("purple")) {
            if (other.colour.equals("purple")) {
                return getRand().nextBoolean();
            } else {
                return true;
            }
        }
        if (other.colour.equals("purple")) {
            return false;
        } else {
            return getRand().nextBoolean();
        }
    }

    public int getCardCountUnderMuseum() {
        return cardCountUnderMuseum;
    }

    public boolean isAbilityUsed() {
        return abilityUsed;
    }

    public void setAbilityUsed(boolean abilityUsed) {
        this.abilityUsed = abilityUsed;
    }
}
