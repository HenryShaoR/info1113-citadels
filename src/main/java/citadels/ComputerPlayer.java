package citadels;

import java.util.*;

import static citadels.Util.println;

public class ComputerPlayer extends Player {
    private final Random rand = new Random();

    public ComputerPlayer(App app, int playerNum) {
        super(app, playerNum);
    }

    /* Abstract Methods Implementations */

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
        if (getCityCards().size() > Const.BISHOP_THRESHOLD) {
            for (int i = 0; i < availableCharacters.size(); i++) {
                if (availableCharacters.get(i).equals("Bishop")) {
                    return i;
                }
            }
        }

        // Slow down the other player's process if the current player is falling behind
        float meanGold = 0, sdGold = 0, meanCitySize = 0, sdCitySize = 0;
        for (Player player : app.getPlayers()) {
            if (player.getPlayerNum() != getPlayerNum()) {
                meanGold += player.getGoldTokens();
                meanCitySize += player.getCityCards().size();
            }
        }
        for (Player player : app.getPlayers()) {
            if (player.getPlayerNum() != getPlayerNum()) {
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

    @Override
    public void gainResources() {
        // Collect coins if the gold tokens are fewer than the threshold
        if (getGoldTokens() < Const.RESOURCE_THRESHOLD_LOWER || (getGoldTokens() < Const.RESOURCE_THRESHOLD_UPPER && rand.nextBoolean())) {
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

    @Override
    public int useAbility(ArrayList<String> characterNames) {
        int target = -1;
        int extraCoinsFromCard;
        switch (getCharacterCard().getName()) {
            // Since the player does not know the character cards of other players, they cannot steal from/kill
            // any given target. Thus, randomly steal/kill someone
            case "Assassin":
                do {
                    target = rand.nextInt(8) + 1;
                    // Redraw if the character cannot be in any player's hand
                } while (getFaceUpCharactersNames().contains(characterNames.get(target - 1)));
                break;
            case "Thief":
                do {
                    target = rand.nextInt(7) + 2;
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
                    if (target.getPlayerNum() != getPlayerNum()) {
                        getCharacterCard().useAbility(this, "swap " + target.getPlayerNum());
                    }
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
                    if (building > maxBuilding ||
                            (building == maxBuilding && player.getGoldTokens() > target.getGoldTokens()) ||
                            (building == maxBuilding && player.getGoldTokens() == target.getGoldTokens() && rand.nextBoolean())) {
                        target = player;
                        maxBuilding = building;
                    }
                }
                int targetCardIndex = 0, maxCardValue = -1;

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
                        continue;
                    }

                    int cardValue = card.getCost();
                    if (card.getAbility().contains("worth 8 points")) {
                        cardValue = 8;
                    }
                        if (card.getCost() <= getGoldTokens() - ((hasGreatWall) ? 0 : 1)) {
                            if (cardValue > maxCardValue || (cardValue == maxCardValue && card.betterColourThan(target.getCityCards().get(targetCardIndex)))) {
                                targetCardIndex = i;
                                maxCardValue = cardValue;
                            }
                        }
                }
                getCharacterCard().useAbility(this, "destroy " + target.getPlayerNum() + " " + (targetCardIndex + 1));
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
                if (mostExpensiveCard.getCost() == affordableBestCard.getCost() || mostExpensiveCard.getCost() - affordableBestCard.getCost() > Const.BUILD_THRESHOLD) {
                    build(Integer.toString(affordableCardNum));
                }
            }
        }
    }

    @Override
    public ComputerPlayer generateStub() {
        return new ComputerPlayer(app, 0);
    }

    /* Helpers */

    private boolean keepCard1(DistrictCard card1, DistrictCard card2) {
        // Get the purple card if there are any
        if (card1.getColour().equals("purple") && !card2.getColour().equals("purple")) {
            return true;
        }
        if (card2.getColour().equals("purple") && !card1.getColour().equals("purple")) {
            return false;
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
                keptCard = chooseCard(card1, card2, "gold");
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

        if (types.contains(card1.getColour()) && !types.contains(card2.getColour())) {
            return true;
        }
        if (types.contains(card2.getColour()) && !types.contains(card1.getColour())) {
            return false;
        }

        // Break tie by selecting the least-costing card
        if (card1.getCost() != card2.getCost()) {
            return card1.getCost() < card2.getCost();
        }

        // Break tie by random selection.
        return rand.nextBoolean();
    }

    private int chooseCard(DistrictCard card1, DistrictCard card2, String colour) {
        if (card1.getColour().equals(colour) && !card2.getColour().equals(colour)) {
            return 1;
        }
        if (card2.getColour().equals(colour) && !card1.getColour().equals(colour)) {
            return 2;
        }
        return 0;
    }
}
