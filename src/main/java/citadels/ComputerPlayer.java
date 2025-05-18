package citadels;

import java.util.*;

import static citadels.Util.getRand;
import static citadels.Util.println;

/**
 * Represents a computer-controlled player in the Citadels game.
 * Implements intelligent decision-making for all player actions based on game state and thresholds.
 */
public class ComputerPlayer extends Player {
    /**
     * Constructs a new computer player.
     *
     * @param app       The main game application instance
     * @param playerNum The player's number/ID in the game
     */
    public ComputerPlayer(App app, int playerNum) {
        super(app, playerNum);
    }

    /* Abstract Methods Implementations */

    /**
     * Logic for choosing a character card.
     *
     * @param characterCards List of available character cards to choose from
     * @param faceUpCards    List of face-up character cards that cannot be chosen
     * @return The index of the chosen character card
     */
    @Override
    public int chooseCharacterCard(LinkedList<CharacterCard> characterCards, ArrayList<CharacterCard> faceUpCards) {
        ArrayList<String> availableCharacters = new ArrayList<>();
        for (CharacterCard card : characterCards) {
            availableCharacters.add(card.getName());
        }

        setFaceUpCharactersNames(new ArrayList<>());
        for (CharacterCard card : faceUpCards) {
            getFaceUpCharactersNames().add(card.getName());
        }

        // Select Bishop if the city is almost built.
        if (getCityCards().size() > Threshold.BISHOP.getValue()) {
            for (int i = 0; i < availableCharacters.size(); i++) {
                if (availableCharacters.get(i).equals("Bishop")) {
                    return i;
                }
            }
        }

        // Slow down the other player's process if the current player is falling behind
        float meanGold = 0, sdGold = 0, meanCitySize = 0, sdCitySize = 0;
        for (Player player : app.getPlayers()) {
            meanGold += player.getGoldTokens();
            meanCitySize += player.getCityCards().size();
        }
        meanGold /= app.getPlayers().size();
        meanCitySize /= app.getPlayers().size();
        for (Player player : app.getPlayers()) {
            sdGold += (float) Math.pow(player.getGoldTokens() - meanGold, 2);
            sdCitySize += (float) Math.pow(player.getCityCards().size() - meanCitySize, 2);
        }
        float goldSdDiff = 0;
        if (sdGold != 0) {
            goldSdDiff = (getGoldTokens() - meanGold) / sdGold;
        }
        float citySizeSdDiff = 0;
        if (sdCitySize != 0) {
            citySizeSdDiff = (getCityCards().size() - meanCitySize) / sdCitySize;
        }
        if (goldSdDiff < 0 || citySizeSdDiff < 0) {
            if (goldSdDiff < citySizeSdDiff) {
                // If someone has a large advantage in city size, try to destroy their city or assassinate them
                for (int i = 0; i < availableCharacters.size(); i++) {
                    if (availableCharacters.get(i).equals("Warlord")) {
                        return i;
                    }
                }
                for (int i = 0; i < availableCharacters.size(); i++) {
                    if (availableCharacters.get(i).equals("Assassin")) {
                        return i;
                    }
                }
            } else if (citySizeSdDiff < goldSdDiff) {
                // If someone has a large advantage in gold tokens, try to steal from or assassinate them
                for (int i = 0; i < availableCharacters.size(); i++) {
                    if (availableCharacters.get(i).equals("Thief")) {
                        return i;
                    }
                }
                for (int i = 0; i < availableCharacters.size(); i++) {
                    if (availableCharacters.get(i).equals("Assassin")) {
                        return i;
                    }
                }
            }
            // If the target characters are taken, try to find some other characters that slows the player's process

            if (goldSdDiff < 0) {
                for (int i = 0; i < availableCharacters.size(); i++) {
                    if (availableCharacters.get(i).equals("Thief")) {
                        return i;
                    }
                }
            }
            for (int i = 0; i < availableCharacters.size(); i++) {
                if (availableCharacters.get(i).equals("Warlord")) {
                    return i;
                }
            }
        }

        if (goldSdDiff > 0 && getGoldTokens() > Threshold.ARCHITECT.getValue()) {
            for (int i = 0; i < availableCharacters.size(); i++) {
                if (availableCharacters.get(i).equals("Architect")) {
                    return i;
                }
            }
        }

        // Select magician if cards are bad
        int badCardsNum = 0;
        for (int i = 0; i < getHandCards().size(); i++) {
            DistrictCard card = getHandCards().get(i);
            if (card.getCost() < Threshold.REDRAW.getValue() && !card.getColour().equals("purple")) {
                badCardsNum++;
            }
        }
        if (!getHandCards().isEmpty() && (float) badCardsNum / getHandCards().size() > Threshold.MAGICIAN.getValue()) {
            for (int i = 0; i < availableCharacters.size(); i++) {
                if (availableCharacters.get(i).equals("Magician")) {
                    return i;
                }
            }
        }

        // Get the character that brings the most gold
        Map<String, String> characterOf = new HashMap<>();
        characterOf.put("yellow", "King");
        characterOf.put("blue", "Bishop");
        characterOf.put("green", "Merchant");
        characterOf.put("red", "Warlord");

        Map<String, Integer> sortedCardColours = new LinkedHashMap<>();
        for (DistrictCard card : getCityCards()) {
            sortedCardColours.put(card.getColour(), sortedCardColours.getOrDefault(card.getColour(), 0) + 1);
        }

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(sortedCardColours.entrySet());
        entries.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        sortedCardColours.clear();
        for (Map.Entry<String, Integer> entry : entries) {
            sortedCardColours.put(entry.getKey(), entry.getValue());
        }

        for (String colour : sortedCardColours.keySet()) {
            for (int i = 0; i < availableCharacters.size(); i++) {
                if (availableCharacters.get(i).equals(characterOf.get(colour))) {
                    return i;
                }
            }
        }

        // Return a random available character
        return getRand().nextInt(availableCharacters.size());
    }

    /**
     * Logic for gaining resources.
     * Makes decisions based on current gold tokens and resource thresholds.
     */
    @Override
    public void gainResources() {
        // Collect coins if the gold tokens are fewer than the threshold
        if (getGoldTokens() < Threshold.LOWER_RESOURCE.getValue() || (getGoldTokens() < Threshold.UPPER_RESOURCE.getValue() && getRand().nextBoolean())) {
            addGoldTokens(2);
            println("Player %s collected 2 gold.", getPlayerNum());
            return;
        }

        boolean hasObservatory = false, hasLibrary = false;
        for (DistrictCard card : getCityCards()) {
            if (card.getName().equals("Observatory")) {
                println("Player %d drew 3 cards for Observatory action.", getPlayerNum());
                hasObservatory = true;
            }
            if (card.getName().equals("Library")) {
                println("Player %d kept all cards drawn for Library action.", getPlayerNum());
                hasLibrary = true;
            }
        }

        DistrictCard card1 = app.drawCard();
        DistrictCard card2 = app.drawCard();
        if (hasObservatory) {
            DistrictCard card3 = app.drawCard();
            if (hasLibrary) {
                addCard(card1);
                addCard(card2);
                addCard(card3);
                return;
            }
            DistrictCard kept;

            if (keepCard1(card1, card2)) {
                kept = card1;
                app.discardCard(card2);
            } else {
                kept = card2;
                app.discardCard(card1);
            }

            if (keepCard1(card3, kept)) {
                addCard(card3);
                app.discardCard(kept);
            } else {
                addCard(kept);
                app.discardCard(card3);
            }
        } else {
            if (hasLibrary) {
                addCard(card1);
                addCard(card2);
                return;
            }
            if (keepCard1(card1, card2)) {
                addCard(card1);
                app.discardCard(card2);
            } else {
                addCard(card2);
                app.discardCard(card1);
            }
        }

        println("Player %s collected a card.", getPlayerNum());
    }

    /**
     * Logic for using character abilities.
     *
     * @param characterNames List of character names that can be targeted
     * @return -1 if ability was not used, otherwise returns the target character's rank
     */
    @Override
    public int useAbility(ArrayList<String> characterNames) {
        int target = -1;
        int extraCoinsFromCard;
        switch (getCharacterCard().getName()) {
            // Since the player does not know the character cards of other players, they cannot steal from/kill
            // any given target. Thus, randomly steal/kill someone
            case "Assassin":
                do {
                    target = getRand().nextInt(8) + 1;
                    // Redraw if the character cannot be in any player's hand
                } while (getFaceUpCharactersNames().contains(characterNames.get(target - 1)));
                break;
            case "Thief":
                do {
                    target = getRand().nextInt(7) + 2;
                    // Redraw if the character cannot be in any player's hand
                } while (getFaceUpCharactersNames().contains(characterNames.get(target - 1)));
                break;
            case "King":
                extraCoinsFromCard = gainExtraCoinsFromCard("yellow");
                if (extraCoinsFromCard > 0) {
                    println("Player %d collected %d gold from King action", getPlayerNum(), extraCoinsFromCard);
                    addGoldTokens(extraCoinsFromCard);
                }
                break;
            case "Bishop":
                extraCoinsFromCard = gainExtraCoinsFromCard("blue");
                if (extraCoinsFromCard > 0) {
                    println("Player %d collected %d gold from Bishop action", getPlayerNum(), extraCoinsFromCard);
                    addGoldTokens(extraCoinsFromCard);
                }
                break;
            case "Merchant":
                extraCoinsFromCard = gainExtraCoinsFromCard("gold") + 1;
                println("Player %d collected %d gold from Merchant action", getPlayerNum(), extraCoinsFromCard);
                addGoldTokens(extraCoinsFromCard);
                break;
            case "Architect":
                addCard(app.drawCard());
                addCard(app.drawCard());
                println("Player %d drew 2 cards for Architect action", getPlayerNum());
                break;
            case "Warlord":
                extraCoinsFromCard = gainExtraCoinsFromCard("red");
                if (extraCoinsFromCard > 0) {
                    println("Player %d collected %d gold from Warlord action", getPlayerNum(), extraCoinsFromCard);
                    addGoldTokens(extraCoinsFromCard);
                }
                break;
            case "Magician":
            default:
                return -1;
        }
        return target;
    }

    /**
     * Logic for additional actions during turn.
     */
    @Override
    public void moreActions() {
        // Special abilities
        switch (getCharacterCard().getName()) {
            case "Magician":
                ArrayList<Integer> cardIndexToRedraw = new ArrayList<>();
                for (int i = 0; i < getHandCards().size(); i++) {
                    DistrictCard card = getHandCards().get(i);
                    if (card.getCost() < Threshold.REDRAW.getValue() && !card.getColour().equals("purple")) {
                        cardIndexToRedraw.add(i);
                    }
                }
                // Swap with others if most of the cards are bad
                if (!getHandCards().isEmpty() && (float) cardIndexToRedraw.size() / getHandCards().size() > Threshold.SWAP.getValue()) {
                    // Swap with the player has the most-valued city
                    Player target = app.getPlayers().get(0);
                    int maxValue = -1;
                    for (Player player : app.getPlayers()) {
                        if (player.getPlayerNum() == getPlayerNum()) {
                            continue;  // Avoid swapping with the player itself
                        }

                        int value = 0;
                        for (DistrictCard card : player.getCityCards()) {
                            value += card.getCost();
                        }
                        // Find the player with the most-valued city,
                        // Break tie by gold count and random
                        if (value > maxValue || (value == maxValue && player.getGoldTokens() > target.getGoldTokens() || (value == maxValue && player.getGoldTokens() == target.getGoldTokens() && getRand().nextBoolean()))) {
                            maxValue = value;
                            target = player;
                        }
                    }
                    getCharacterCard().useAbility(this, "swap " + target.getPlayerNum());
                } else if (!cardIndexToRedraw.isEmpty()) {
                    StringBuilder allCardsToRedraw = new StringBuilder();
                    for (int i : cardIndexToRedraw) {
                        allCardsToRedraw.append(" ").append(i + 1);
                    }
                    getCharacterCard().useAbility(this, "redraw" + allCardsToRedraw);
                }
                break;
            case "Warlord":
                // Destroy the most-valued building in the city built by the player with the most city
                Player target = app.getPlayers().get(0);
                int maxBuilding = -1;
                for (Player player : app.getPlayers()) {
                    // Skip the current player and the Bishop (unless assassinated)
                    if (player.getPlayerNum() == getPlayerNum() || (player.getCharacterCard().getName().equalsIgnoreCase("Bishop") && player.isAlive())) {
                        continue;
                    }
                    int building = player.getCityCards().size();
                    if (building > maxBuilding || (building == maxBuilding && player.getGoldTokens() > target.getGoldTokens()) || (building == maxBuilding && player.getGoldTokens() == target.getGoldTokens() && getRand().nextBoolean())) {
                        target = player;
                        maxBuilding = building;
                    }
                }
                int targetCardIndex = -1, maxCardValue = -1;

                boolean hasGreatWall = false;
                for (DistrictCard card : target.getCityCards()) {
                    if (card.getName().equals("Great Wall")) {
                        hasGreatWall = true;
                        break;
                    }
                }

                for (int i = 0; i < target.getCityCards().size(); i++) {
                    DistrictCard card = target.getCityCards().get(i);

                    // Cannot destroy Keep
                    if (card.getName().equals("Keep")) {
                        println("keep");
                        continue;
                    }

                    int cardValue = card.getCost();
                    if (card.getAbility().contains("worth 8 points")) {
                        cardValue = 8;
                    }
                    if (card.getCost() - ((hasGreatWall) ? 0 : 1) <= getGoldTokens()) {
                        if (cardValue > maxCardValue || (cardValue == maxCardValue && card.betterColourThan(target.getCityCards().get(targetCardIndex)))) {
                            targetCardIndex = i;
                            maxCardValue = cardValue;
                        }
                    }
                }
                if (targetCardIndex != -1) {
                    getCharacterCard().useAbility(this, "destroy " + target.getPlayerNum() + " " + (targetCardIndex + 1));
                }
            default:
                break;
        }

        // Build actions
        boolean hasFactory = false;
        for (DistrictCard card : getCityCards()) {
            if (card.getName().equals("Factory")) {
                hasFactory = true;
                break;
            }
        }

        for (int i = 0; i < ((getCharacterCard().getName().equals("Architect")) ? 3 : 1); i++) {
            DistrictCard affordableBestCard = null;
            DistrictCard mostExpensiveCard = null;
            int affordableCardNum = 0;
            for (DistrictCard card : getHandCards()) {
                if (card.getCost() - ((hasFactory) ? 1 : 0) <= getGoldTokens()) {
                    if (notDuplicated(card) && (affordableBestCard == null || affordableBestCard.getCost() > card.getCost() || (affordableBestCard.getCost() == card.getCost() && card.betterColourThan(affordableBestCard)))) {
                        affordableBestCard = card;
                        affordableCardNum = getHandCards().indexOf(card) + 1;
                    }
                }
                if (notDuplicated(card) && (mostExpensiveCard == null || mostExpensiveCard.getCost() > card.getCost() || (mostExpensiveCard.getCost() == card.getCost() && card.betterColourThan(mostExpensiveCard)))) {
                    mostExpensiveCard = card;
                }
            }
            if (affordableBestCard != null && mostExpensiveCard != null) {
                // Build if the player can afford the most expensive card, or the most expensive card is too unreachable
                if (mostExpensiveCard.getCost() == affordableBestCard.getCost() || mostExpensiveCard.getCost() - affordableBestCard.getCost() > Threshold.BUILD.getValue()) {
                    build(Integer.toString(affordableCardNum));
                }
            }
        }
    }

    /**
     * Generates a stub instance of a computer player.
     * Used for testing and JSON serialization.
     *
     * @return A new ComputerPlayer instance
     */
    @Override
    public ComputerPlayer generateStub() {
        return new ComputerPlayer(app, 0);
    }

    /* Helpers */

    /**
     * Helper method to decide which card to keep when drawing multiple cards.
     *
     * @param card1 First card to compare
     * @param card2 Second card to compare
     * @return true if card1 should be kept, false if card2 should be kept
     */
    public boolean keepCard1(DistrictCard card1, DistrictCard card2) {
        // Get the purple card if one and only one of the cards is purple
        if (card1.getColour().equals("purple") ^ card2.getColour().equals("purple")) {
            return card1.getColour().equals("purple");
        }

        // Get the card that will earn more character bonus points
        int keptCard = 0;
        switch (getCharacterCard().getName()) {
            case "King":
                keptCard = chooseCard(card1, card2, "yellow");
                break;
            case "Bishop":
                keptCard = chooseCard(card1, card2, "blue");
                break;
            case "Merchant":
                keptCard = chooseCard(card1, card2, "green");
                break;
            case "Architect":
                keptCard = chooseCard(card1, card2, "red");
                break;
        }
        if (keptCard != 0) {
            return keptCard == 1;
        }

        // Choose the card so that "at least one district of each type"
        Set<String> types = new HashSet<>();
        ArrayList<DistrictCard> allCards = new ArrayList<>();
        allCards.addAll(getCityCards());
        allCards.addAll(getHandCards());
        for (DistrictCard card : allCards) {
            types.add(card.getColour());
        }

        if (types.contains(card1.getColour()) ^ types.contains(card2.getColour())) {
            return types.contains(card1.getColour());
        }

        // Break tie by selecting the least-costing card
        if (card1.getCost() != card2.getCost()) {
            return card1.getCost() < card2.getCost();
        }

        // Break tie by random selection.
        return getRand().nextBoolean();
    }

    /**
     * Helper method to choose between two cards based on color preference.
     * Used for optimizing district color combinations.
     *
     * @param card1  First card to compare
     * @param card2  Second card to compare
     * @param colour Preferred color to consider
     * @return 1 if card1 is chosen, 2 if card2 is chosen
     */
    private int chooseCard(DistrictCard card1, DistrictCard card2, String colour) {
        if (card1.getColour().equals(colour) ^ card2.getColour().equals(colour)) {
            return card1.getColour().equals(colour) ? 1 : 2;
        }
        return 0;
    }
}
