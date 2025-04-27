package citadels;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;

import static citadels.Util.println;

public abstract class Player {
    protected ArrayList<DistrictCard> handCards = new ArrayList<>();
    protected final ArrayList<DistrictCard> cityCards = new ArrayList<>();
    protected ArrayList<String> faceUpCharactersNames = new ArrayList<>();
    protected final App app;
    protected final int playerNum;
    private int goldTokens = 0;
    private int builtCount = 0;
    private boolean abilityUsed = false;
    private boolean firstCity = false;
    private boolean alive = true;
    private CharacterCard characterCard;

    public Player(App app, int playerNum) {
        this.app = app;
        this.playerNum = playerNum;
    }

    public int getPlayerNum() {
        return playerNum;
    }

    public void destroyCard(DistrictCard card) {
        app.addDestroyed(card);
        cityCards.remove(card);
    }

    public void addGoldTokens(int goldTokens) {
        this.goldTokens += goldTokens;
    }

    public int getGoldTokens() {
        return goldTokens;
    }

    public void setGoldTokens(int goldTokens) {
        this.goldTokens = goldTokens;
    }

    public void addCard(DistrictCard card) {
        handCards.add(card);
    }

    public ArrayList<DistrictCard> getHandCards() {
        return handCards;
    }

    public abstract int chooseCharacterCard(LinkedList<CharacterCard> characterCards, ArrayList<CharacterCard> faceUpCards);

    public CharacterCard getCharacterCard() {
        return characterCard;
    }

    public void setCharacterCard(CharacterCard characterCard) {
        this.characterCard = characterCard;
    }

    public abstract void gainResources();

    /**
     * @param characterNames - the names of the characters that the player can use the ability on in the order of.
     * @return -1 is the player did not use the ability, otherwise return the target player number.
     */
    public abstract int useAbility(ArrayList<String> characterNames);

    public abstract void moreActions();

    public ArrayList<DistrictCard> getCityCards() {
        return cityCards;
    }

    private void printRow(Object leftCol, Object rightCol) {
        println("| " + String.format("%" + 36 + "s", leftCol) + " | " + String.format("%-" + 16 + "s", rightCol) + " |");
    }

    public int calculateScore() {
        final String divider = "+--------------------------------------+------------------+";
        println("\n\nScore calculation breakdown for Player %d", playerNum);
        println(divider);
        printRow("Item", "Scores Rewarded");
        println(divider);
        int score = 0;
        Set<String> types = new HashSet<>();
        for (DistrictCard card : cityCards) {
            // Score points equal to the building cost of each district.
            score += card.getCost();
            printRow(card.getName(), card.getCost());
        }
        println(divider);
        printRow("Total costs to build the city", score);
        for (DistrictCard card : cityCards) {
            // Score any extra points from your unique districts.
            switch (card.getName()) {
                case "Dragon Gate":
                case "University":
                    printRow("Ability of " + card.getName(), 2);
                    score += 2;
                    break;
                case "Imperial Treasury":
                    printRow("Ability of " + card.getName(), getGoldTokens());
                    score += getGoldTokens();
                    break;
                case "Map Room":
                    printRow("Ability of " + card.getName(), getHandCards().size());
                    score += getHandCards().size();
                    break;
                case "Wishing Well":
                    int delta = 0;
                    for (DistrictCard card2 : cityCards) {
                        if (card2.getColour().equals("purple")) {
                            delta++;
                        }
                    }
                    delta--;
                    printRow("Ability of " + card.getName(), delta);
                    score += delta;
                    break;
            }
            types.add(card.getColour());
        }
        // If your cityCards has at least one district of each type, score 3 points.
        if (types.size() == 5) {
            printRow("Building a District of Each Type", 3);
            score += 3;
        }
        // The player who first completed their city scores 4 points.
        if (firstCity) {
            printRow("The First to Complete a City", 4);
            score += 4;
        } else {
            // Any other player who completed their city scores 2 points
            if (cityCards.size() >= 8) {
                printRow("Completing a City", 2);
                score += 2;
            }
        }
        println(divider);
        printRow("Total Score", score);
        println(divider);
        return score;
    }

    public void setFirstCity(boolean firstCity) {
        this.firstCity = firstCity;
    }

    public int gainExtraCoinsFromCard(String colour) {
        int coinsToGain = 0;
        for (DistrictCard card : getCityCards()) {
            if (card.getColour().equals(colour) || card.getName().equals("School Of Magic")) {
                coinsToGain++;
            }
        }
        return coinsToGain;
    }
    
    public abstract boolean build(String targetNum);

    public int getBuiltCount() {
        return builtCount;
    }

    public void setBuiltCount(int builtCount) {
        this.builtCount = builtCount;
    }

    public boolean notDuplicated(DistrictCard targetCard) {
        for (DistrictCard card : cityCards) {
            if (card.getName().equals(targetCard.getName())) {
                return false;
            }
        }
        return true;
    }

    public void verifyFirstCity() {
        if (getCityCards().size() >= 8) {
            boolean isFirstCity = true;
            for (Player player : app.getPlayers()) {
                if (player.getBuiltCount() >= 8) {
                    isFirstCity = false;
                    break;
                }
            }
            setFirstCity(isFirstCity);
        }
    }

    public boolean isAbilityUsed() {
        return abilityUsed;
    }

    public void setAbilityUsed(boolean abilityUsed) {
        this.abilityUsed = abilityUsed;
    }

    public void swapHandCards(Player other) {
        ArrayList<DistrictCard> temp = handCards;
        handCards = other.handCards;
        other.handCards = temp;
    }

    public void redraw(DistrictCard card) {
        handCards.remove(card);
        handCards.add(app.drawCard());
        app.discardCard(card);
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }
}
