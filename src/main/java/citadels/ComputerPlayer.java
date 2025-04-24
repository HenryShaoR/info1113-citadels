package citadels;

import java.util.*;

import static citadels.Util.println;

public class ComputerPlayer extends Player {
    private final Random rand = new Random();

    public ComputerPlayer(App app) {
        super(app);
    }

    /**
     * Choose the character card with the lowest number to gain the advantage of playing earlier.
     */
    @Override
    public int chooseCharacterCard(LinkedList<CharacterCard> characterCards) {
        CharacterCard smallestCard = characterCards.get(0);
        for (CharacterCard characterCard : characterCards) {
            if (characterCard.getNumber() < smallestCard.getNumber()) {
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
    public DistrictCard gainResources(int playerInex) {
        // Collect coins if the gold tokens are fewer than the threshold
        if (getGoldTokens() < Const.RESOURCE_THRESHOLD) {
            println("Player %s collected 2 gold.", playerInex + 1);
            return null;
        }

        println("[WARN: Unspecified Output] Player %s collected a card.", playerInex + 1);
        DistrictCard card1 = app.drawCard();
        DistrictCard card2 = app.drawCard();

        // Get the purple card if there are any
        if (card1.getColour().equals("purple") && !card2.getColour().equals("purple")) {
            app.discardCard(card2);
            return card1;
        }
        if (card2.getColour().equals("purple") && !card1.getColour().equals("purple")) {
            app.discardCard(card1);
            return card2;
        }

        // Get the card that will earn more character bonus points
        DistrictCard keptCard;
        switch (getCharacterCard().getName()) {
            case "King":
                keptCard = chooseCard(card1, card2, "yellow");
                if (keptCard != null) {
                    return keptCard;
                }
                break;
            case "Bishop":
                keptCard = chooseCard(card1, card2, "blue");
                if (keptCard != null) {
                    return keptCard;
                }
                break;
            case "Merchant":
                keptCard = chooseCard(card1, card2, "gold");
                if (keptCard != null) {
                    return keptCard;
                }
                break;
            case "Architect":
                keptCard = chooseCard(card1, card2, "red");
                if (keptCard != null) {
                    return keptCard;
                }
                break;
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
            return card1;
        }
        if (types.contains(card2.getColour()) && !types.contains(card1.getColour())) {
            app.discardCard(card1);
            return card2;
        }

        // Break tie by selecting the least-costing card
        if (card1.getCost() != card2.getCost()) {
            if (card1.getCost() < card2.getCost()){
                app.discardCard(card2);
                return card1;
            } else {
                app.discardCard(card1);
                return card2;
            }
        }

        // Break tie by random selection.
        if (rand.nextBoolean()) {
            app.discardCard(card2);
            return card1;
        } else {
            app.discardCard(card1);
            return card2;
        }
    }

    @Override
    public int useAbility(ArrayList<String> characterNames, int playerNum) {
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
                println("You chose to kill the %s.", characterNames.get(target - 1));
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
                println("You chose to steal from the %s.", characterNames.get(target - 1));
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
    public int useDistrictAbility() {
        return 0;
    }
}
