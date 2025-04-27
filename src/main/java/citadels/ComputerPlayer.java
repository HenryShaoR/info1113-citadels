package citadels;

import java.util.*;

import static citadels.Util.println;

public class ComputerPlayer extends Player {
    private final Random rand = new Random();

    public ComputerPlayer(App app, int playerNum) {
        super(app, playerNum);
    }

    @Override
    public int chooseCharacterCard(LinkedList<CharacterCard> characterCards) {
        ArrayList<String> availableCharacters = new ArrayList<>();
        for (CharacterCard card : characterCards) {
            availableCharacters.add(card.getName());
        }

        // Select Bishop if the city is almost built.
        if (cityCards.size() > Const.BISHOP_THRESHOLD) {
            for (int i = 0; i < availableCharacters.size(); i++) {
                if (availableCharacters.get(i).equals("Bishop")) {
                    return i;
                }
            }
        }

        // Slow down the other player's process if the current player is falling behind
        float meanGold = 0, sdGold = 0, meanCitySize = 0, sdCitySize = 0;
        for (Player player : app.getPlayers()) {
            if (player.playerNum != playerNum) {
                meanGold += player.getGoldTokens();
                meanCitySize += player.getCityCards().size();
            }
        }
        for (Player player : app.getPlayers()) {
            if (player.playerNum != playerNum) {
                sdGold += (float) Math.pow(player.getGoldTokens() - meanGold, 2);
                sdCitySize += (float) Math.pow(player.getCityCards().size() - meanCitySize, 2);
            }
        }
        float goldSdDiff = 0;
        if (sdGold != 0) {
            goldSdDiff = (meanGold - getGoldTokens()) / sdGold;
        }
        float citySizeSdDiff = 0;
        if (sdCitySize != 0) {
            citySizeSdDiff = (meanCitySize - getCityCards().size()) / sdCitySize;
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
            } else {
                for (int i = 0; i < availableCharacters.size(); i++) {
                    if (availableCharacters.get(i).equals("Warlord")) {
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

        if (goldSdDiff > 0 && getGoldTokens() > Const.ARCHITECT_THRESHOLD) {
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
            if (card.getCost() < Const.REDRAW_THRESHOLD && !card.getColour().equals("purple")) {
                badCardsNum++;
            }
        }
        if (!getHandCards().isEmpty() && (float) badCardsNum / getHandCards().size() > Const.MAGICIAN_THRESHOLD) {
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
        return rand.nextInt(availableCharacters.size());
    }

    private DistrictCard chooseCard(DistrictCard card1, DistrictCard card2, String colour) {
        if (card1.getColour().equals(colour) && !card2.getColour().equals(colour)) {
            app.discardCard(card2);
            return card1;
        }
        if (card2.getColour().equals(colour) && !card1.getColour().equals(colour)) {
            app.discardCard(card1);
            return card2;
        }
        return null;
    }

    @Override
    public void gainResources() {
        // Collect coins if the gold tokens are fewer than the threshold
        if (getGoldTokens() < Const.RESOURCE_THRESHOLD_LOWER || (getGoldTokens() < Const.RESOURCE_THRESHOLD_UPPER && rand.nextBoolean())) {
            addGoldTokens(2);
            println("Player %s collected 2 gold.", playerNum);
            return;
        }

        println("[WARN: Unspecified Output] Player %s collected a card.", playerNum);
        DistrictCard card1 = app.drawCard();
        DistrictCard card2 = app.drawCard();

        // Get the purple card if there are any
        if (card1.getColour().equals("purple") && !card2.getColour().equals("purple")) {
            app.discardCard(card2);
            addCard(card1);
            return;
        }
        if (card2.getColour().equals("purple") && !card1.getColour().equals("purple")) {
            app.discardCard(card1);
            addCard(card2);
            return;
        }

        // Get the card that will earn more character bonus points
        DistrictCard keptCard = null;
        switch (getCharacterCard().getName()) {
            case "King":
                keptCard = chooseCard(card1, card2, "yellow");
                break;
            case "Bishop":
                keptCard = chooseCard(card1, card2, "blue");
                break;
            case "Merchant":
                keptCard = chooseCard(card1, card2, "gold");
                break;
            case "Architect":
                keptCard = chooseCard(card1, card2, "red");
                break;
        }
        if (keptCard != null) {
            addCard(keptCard);
            return;
        }

        // Choose the card so that "at least one district of each type"
        Set<String> types = new HashSet<>();
        ArrayList<DistrictCard> allCards = new ArrayList<>();
        allCards.addAll(getCityCards());
        allCards.addAll(getHandCards());
        for (DistrictCard card : allCards) {
            types.add(card.getColour());
        }

        if (types.contains(card1.getColour()) && !types.contains(card2.getColour())) {
            app.discardCard(card2);
            addCard(card1);
            return;
        }
        if (types.contains(card2.getColour()) && !types.contains(card1.getColour())) {
            app.discardCard(card1);
            addCard(card2);
            return;
        }

        // Break tie by selecting the least-costing card
        if (card1.getCost() != card2.getCost()) {
            if (card1.getCost() < card2.getCost()) {
                app.discardCard(card2);
                addCard(card1);
            } else {
                app.discardCard(card1);
                addCard(card2);
            }
            return;
        }

        // Break tie by random selection.
        if (rand.nextBoolean()) {
            app.discardCard(card2);
            addCard(card1);
        } else {
            app.discardCard(card1);
            addCard(card2);
        }
    }

    @Override
    public int useAbility(ArrayList<String> characterNames) {
        int target = -1;
        int extraCoinsFromCard;
        ArrayList<Player> players = app.getPlayers();
        switch (getCharacterCard().getName()) {
            case "Assassin":
                // Kill the player who has the maximum score

                int maxScoreIndex = 1, maxScore = -1;
                for (int i = 1; i < characterNames.size(); i++) {
                    for (Player player : players) {
                        if (player.getCharacterCard().getName().equals(characterNames.get(i))) {
                            int score = player.calculateScore();
                            if (score > maxScore || (score == maxScore && rand.nextBoolean())) {
                                maxScore = score;
                                maxScoreIndex = i;
                            }
                        }
                    }
                }

                target = maxScoreIndex + 1;
                break;
            case "Thief":
                // Steal from the player who has the maximum gold coins

                int richest = 2, maxGold = -1;
                for (int i = 2; i < characterNames.size(); i++) {
                    for (Player player : players) {
                        if (player.getCharacterCard().getName().equals(characterNames.get(i))) {
                            if (player.getGoldTokens() > maxGold || (player.getGoldTokens() == maxGold && rand.nextBoolean())) {
                                maxGold = player.getGoldTokens();
                                richest = i;
                            }
                        }
                    }
                }

                target = richest + 1;
                break;
            case "King":
                extraCoinsFromCard = gainExtraCoinsFromCard("yellow");
                if (extraCoinsFromCard > 0) {
                    println("Player %d collected %d gold from King action", playerNum, extraCoinsFromCard);
                    addGoldTokens(extraCoinsFromCard);
                }
                break;
            case "Bishop":
                extraCoinsFromCard = gainExtraCoinsFromCard("blue");
                if (extraCoinsFromCard > 0) {
                    println("Player %d collected %d gold from Bishop action", playerNum, extraCoinsFromCard);
                    addGoldTokens(extraCoinsFromCard);
                }
                break;
            case "Merchant":
                extraCoinsFromCard = gainExtraCoinsFromCard("gold") + 1;
                println("Player %d collected %d gold from Merchant action", playerNum, extraCoinsFromCard);
                addGoldTokens(extraCoinsFromCard);
                break;
            case "Architect":
                addCard(app.drawCard());
                addCard(app.drawCard());
                println("Player %d drew 2 cards for Architect action", playerNum);
                break;
            case "Warlord":
                extraCoinsFromCard = gainExtraCoinsFromCard("red");
                if (extraCoinsFromCard > 0) {
                    println("Player %d collected %d gold from Warlord action", playerNum, extraCoinsFromCard);
                    addGoldTokens(extraCoinsFromCard);
                }
                break;
            case "Magician":
            default:
                return -1;
        }
        return target;
    }

    @Override
    public void moreActions() {
        // Special abilities
        switch (getCharacterCard().getName()) {
            case "Magician":
                ArrayList<Integer> cardIndexToRedraw = new ArrayList<>();
                for (int i = 0; i < getHandCards().size(); i++) {
                    DistrictCard card = getHandCards().get(i);
                    if (card.getCost() < Const.REDRAW_THRESHOLD && !card.getColour().equals("purple")) {
                        cardIndexToRedraw.add(i);
                    }
                }
                // Swap with others if most of the cards are bad
                if (!getHandCards().isEmpty() && (float) cardIndexToRedraw.size() / getHandCards().size() > Const.SWAP_THRESHOLD) {
                    // Swap with the player has the most-valued city
                    Player target = app.getPlayers().get(0);
                    int maxValue = -1;
                    for (Player player : app.getPlayers()) {
                        int value = 0;
                        for (DistrictCard card : player.getCityCards()) {
                            value += card.getCost();
                        }
                        // Find the player with the most-valued city,
                        // Break tie by gold count and random
                        if (value > maxValue ||
                                (value == maxValue && player.getGoldTokens() > target.getGoldTokens() ||
                                        (value == maxValue && player.getGoldTokens() == target.getGoldTokens() && rand.nextBoolean()))) {
                            maxValue = value;
                            target = player;
                        }
                    }
                    if (target.playerNum != playerNum) {
                        takeAction("action swap " + target.playerNum);
                    }
                } else if (!cardIndexToRedraw.isEmpty()) {
                    StringBuilder allCardsToRedraw = new StringBuilder();
                    for (int i : cardIndexToRedraw) {
                        allCardsToRedraw.append(" ").append(i + 1);
                    }
                    takeAction("action redraw" + allCardsToRedraw);
                }
                break;
            case "Warlord":
                // Destroy the most-valued building in the city built by the player with the most city
                Player target = app.getPlayers().get(0);
                int maxBuilding = -1;
                for (Player player : app.getPlayers()) {
                    // Skip the current player and the Bishop (unless assassinated)
                    if (player.playerNum == playerNum || (player.getCharacterCard().getName().equalsIgnoreCase("Bishop") && player.isAlive())) {
                        continue;
                    }
                    int building = player.getCityCards().size();
                    if (building > maxBuilding ||
                            (building == maxBuilding && player.getGoldTokens() > target.getGoldTokens()) ||
                            (building == maxBuilding && player.getGoldTokens() == target.getGoldTokens() && rand.nextBoolean())) {
                        target = player;
                        maxBuilding = building;
                    }
                }
                int targetCardIndex = 0, maxCardValue = -1;
                for (int i = 0; i < target.getCityCards().size(); i++) {
                    DistrictCard card = target.getCityCards().get(i);

                    // Cannot destroy Keep
                    if (card.getName().equals("Keep")) {
                        continue;
                    }

                    int cardValue = card.getCost();
                    if (card.getAbility().contains("worth 8 points")) {
                        cardValue = 8;
                    }
                    if (cardValue > maxCardValue || (cardValue == maxCardValue && card.betterColourThan(target.getCityCards().get(targetCardIndex)))) {
                        targetCardIndex = i;
                        maxCardValue = cardValue;
                    }
                }
                takeAction("action destroy " + target.playerNum + " " + (targetCardIndex + 1));
            default:
                break;
        }

        // Build actions
        for (int i = 0; i < ((getCharacterCard().getName().equals("Architect")) ? 3 : 1); i++) {
            DistrictCard affordableBestCard = null;
            DistrictCard mostExpensiveCard = null;
            int affordableCardNum = 0;
            for (DistrictCard card : getHandCards()) {
                if (card.getCost() <= getGoldTokens()) {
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
                if (mostExpensiveCard.getCost() == affordableBestCard.getCost() || mostExpensiveCard.getCost() - affordableBestCard.getCost() > Const.BUILD_THRESHOLD ) {
                    build(Integer.toString(affordableCardNum));
                }
            }
        }
    }

    @Override
    public boolean build(String targetNum) {
        DistrictCard card = getHandCards().get(Integer.parseInt(targetNum) - 1);
        if (card == null || card.getCost() > getGoldTokens()) {
            return false;
        }
        handCards.remove(card);
        cityCards.add(card);
        println("Player %d built a %s in their city.", playerNum, card.toString());
        setBuiltCount(getBuiltCount() + 1);
        addGoldTokens(-card.getCost());

        verifyFirstCity();
        return true;
    }
}
