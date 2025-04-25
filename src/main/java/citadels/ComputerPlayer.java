package citadels;

import java.util.*;

import static citadels.Util.println;

public class ComputerPlayer extends Player {
    private final Random rand = new Random();

    public ComputerPlayer(App app, int playerNum) {
        super(app, playerNum);
    }

    /**
     * Choose the character card with the lowest number to gain the advantage of playing earlier.
     */
    @Override
    public int chooseCharacterCard(LinkedList<CharacterCard> characterCards) {
        CharacterCard smallestCard = characterCards.get(0);
        for (CharacterCard characterCard : characterCards) {
            if (characterCard.getRank() < smallestCard.getRank()) {
                smallestCard = characterCard;
            }
        }
        for (int i = 0; i < characterCards.size(); i++) {
            if (smallestCard == characterCards.get(i)) {
                setCharacterCard(characterCards.get(i));
                return i;
            }
        }
        throw new RuntimeException("Cannot find the intended card");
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
    public boolean useAbility(String param) {String[] decomposed = param.split(" ");
        int playerIndex;
        switch (getCharacterCard().getName()) {
            case "Magician":
                if (decomposed[0].equalsIgnoreCase("swap")) {
                    playerIndex = Integer.parseInt(decomposed[1]) - 1;
                    swapHandCards(app.getPlayers().get(playerIndex));
                    setAbilityUsed(true);
                    return true;
                }

                Set<DistrictCard> cardsToRedraw = new HashSet<>();
                for (int i = 1; i < decomposed.length; i++) {
                    int cardIndex;
                    cardIndex = Integer.parseInt(decomposed[1]) - 1;
                    cardsToRedraw.add(getHandCards().get(cardIndex));
                }
                for (DistrictCard card : cardsToRedraw) {
                    handCards.remove(card);
                    handCards.add(app.drawCard());
                    app.discardCard(card);
                }
                setAbilityUsed(true);
                return true;
            case "Warlord":
                Player target;
                playerIndex = Integer.parseInt(decomposed[1]) - 1;
                target = app.getPlayers().get(playerIndex);

                int cardIndex;
                DistrictCard card;

                cardIndex = Integer.parseInt(decomposed[2]) - 1;
                card = target.getCityCards().get(cardIndex);
                
                card.setDestroyed(true);
                println("Destroyed %s", card.toString());

                return true;
            default:
                println("Your character does not have any special ability that requires 'action' command.");
                return false;
        }
    }

    @Override
    public void moreActions() {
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
                if (mostExpensiveCard.getCost() != affordableBestCard.getCost() || mostExpensiveCard.getCost() - affordableBestCard.getCost() > Const.BUILD_THRESHOLD ) {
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
