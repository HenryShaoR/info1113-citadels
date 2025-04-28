package citadels;

import processing.data.JSONObject;

import java.util.HashSet;
import java.util.Set;

import static citadels.Util.println;

public class CharacterCard extends Card {
    private int rank;

    public CharacterCard(App app, String name, String ability, int rank) {
        super(app, name, ability);
        this.rank = rank;
    }

    /* Abstract Methods Implementations */

    @Override
    public String toString() {
        return getName() + ": " + getAbility();
    }

    @Override
    public boolean useAbility(Player player, String param) {
        String[] decomposed = param.split(" ");
        int playerIndex;
        switch (player.getCharacterCard().getName()) {
            case "Magician":
                if (player.isAbilityUsed()) {
                    println("You cannot use this ability again in this turn.");
                    return false;
                }
                if (!decomposed[0].equalsIgnoreCase("swap") && !decomposed[0].equalsIgnoreCase("redraw")) {
                    println("Unknown action %s, type 'action' for help.", decomposed[0]);
                    return false;
                }
                if (decomposed[0].equalsIgnoreCase("swap") && decomposed.length != 2) {
                    println("Wrong number of arguments. Expected %d, Got %d.", 3, decomposed.length + 1);
                    return false;
                }
                if (decomposed[0].equalsIgnoreCase("redraw") && decomposed.length == 1) {
                    println("Too few arguments. Expected at least 3, Got 2");
                    return false;
                }
                if (decomposed[0].equalsIgnoreCase("swap")) {
                    try {
                        playerIndex = Integer.parseInt(decomposed[1]) - 1;
                        if (playerIndex < 0 || playerIndex >= app.getPlayers().size()) {
                            throw new NumberFormatException();
                        }
                        if (playerIndex == player.getPlayerNum() - 1) {
                            println("You cannot swap cards with yourself.");
                            return false;
                        }
                        player.swapHandCards(app.getPlayers().get(playerIndex));
                        player.setAbilityUsed(true);
                        println("Player %d swapped cards with Player %d.", player.getPlayerNum(), playerIndex + 1);
                        return true;
                    } catch (NumberFormatException e) {
                        println("Invalid player number. Expected a number between 1 and %d, Got %s.", app.getPlayers().size(), decomposed[1]);
                        return false;
                    }
                }

                // Use a set to remove the duplicated card IDs from the input.
                Set<DistrictCard> cardsToRedraw = new HashSet<>();
                for (int i = 1; i < decomposed.length; i++) {
                    int cardIndex;
                    try {
                        cardIndex = Integer.parseInt(decomposed[i]) - 1;
                        if (cardIndex < 0 || cardIndex >= player.getHandCards().size()) {
                            throw new NumberFormatException();
                        }
                        cardsToRedraw.add(player.getHandCards().get(cardIndex));
                    } catch (NumberFormatException e) {
                        println("Invalid card ID. Expected a number between 1 and %d, Got %s at Position %d.", player.getHandCards().size(), decomposed[i], i);
                        return false;
                    }
                }
                for (DistrictCard card : cardsToRedraw) {
                    player.redraw(card);
                }
                player.setAbilityUsed(true);
                println("Player %d redrew %d cards.", player.getPlayerNum(), cardsToRedraw.size());
                return true;
            case "Warlord":
                if (player.isAbilityUsed()) {
                    println("You cannot use this ability again in this turn.");
                    return false;
                }
                if (!decomposed[0].equalsIgnoreCase("destroy")) {
                    println("Unknown action %s, type 'action' for help.", decomposed[0]);
                    return false;
                }
                if (decomposed.length != 3) {
                    println("Wrong number of arguments. Expected %d, Got %d.", 4, decomposed.length + 1);
                    return false;
                }

                Player target;

                try {
                    playerIndex = Integer.parseInt(decomposed[1]) - 1;
                    if (playerIndex < 0 || playerIndex >= app.getPlayers().size()) {
                        throw new NumberFormatException();
                    }
                    if (playerIndex == player.getPlayerNum() - 1) {
                        println("You cannot destroy your own city.");
                        return false;
                    }
                    target = app.getPlayers().get(playerIndex);
                } catch (NumberFormatException e) {
                    println("Invalid player number. Expected a number between 1 and %d, Got %s.", app.getPlayers().size(), decomposed[1]);
                    return false;
                }

                int cardIndex;
                DistrictCard card;
                boolean hasGreatWall = false;

                if (target.getCharacterCard().getName().equalsIgnoreCase("Bishop") && target.isAlive()) {
                    println("You cannot destroy a district Bishop while the character is alive.");
                    return false;
                }

                if (target.getCityCards().size() >= 8) {
                    println("You cannot destroy a district in a city with 8 or more districts.");
                    return false;
                }

                try {
                    cardIndex = Integer.parseInt(decomposed[2]) - 1;
                    if (cardIndex < 0 || cardIndex >= target.getCityCards().size()) {
                        throw new NumberFormatException();
                    }
                    card = target.getCityCards().get(cardIndex);
                } catch (NumberFormatException e) {
                    println("Invalid card ID. Player %d has %d cards. Expected a number between 1 and %d, Got %s.", playerIndex + 1, target.getCityCards().size(), target.getCityCards().size(), decomposed[2]);
                    return false;
                }

                if (card.getName().equalsIgnoreCase("Keep")) {
                    println("The Keep cannot be destroyed by the Warlord");
                    return false;
                }

                if (app.isDestroyed(card)) {
                    println("The selected card is already destroyed.");
                    return false;
                }

                for (DistrictCard cityCard : target.getCityCards()) {
                    if (cityCard.getName().equals("Great Wall")) {
                        hasGreatWall = true;
                        break;
                    }
                }

                if (card.getCost() - ((hasGreatWall) ? 0 : 1) > player.getGoldTokens()) {
                    println("You cannot afford to destroy this card.");
                    return false;
                }

                target.destroyCard(card, true);
                player.addGoldTokens(-card.getCost() + ((hasGreatWall) ? 0 : 1));
                player.setAbilityUsed(true);
                println("Destroyed %s from Player %d's City", card.toString(), target.getPlayerNum());

                return true;
            default:
                println("Your character does not have any special ability that requires 'action' command.");
                return false;
        }
    }

    @Override
    public void loadJSON(JSONObject obj) {
        setAbility(obj.getString("ability"));
        setName(obj.getString("name"));

        rank = obj.getInt("rank");
    }

    @Override
    public JSONObject exportJSON() {
        JSONObject card = new JSONObject();

        card.setString("name", getName());
        card.setString("ability", getAbility());

        card.setInt("rank", rank);

        return card;
    }

    @Override
    public CharacterCard generateStub() {
        return new CharacterCard(app, "", "", 0);
    }

    /* Getters */

    public int getRank() {
        return rank;
    }
}
