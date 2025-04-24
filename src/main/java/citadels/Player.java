package citadels;


import java.util.*;

public abstract class Player {
    private final ArrayList<DistrictCard> handCards = new ArrayList<>();
    private final ArrayList<DistrictCard> cityCards = new ArrayList<>();
    private boolean firstCity = false;
    private int goldTokens = 0;
    private CharacterCard characterCard;
    protected App app;

    public Player(App app) {
        this.app = app;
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

    public DistrictCard getCard(int cardIndex) {
        return handCards.get(cardIndex);
    }

    public ArrayList<DistrictCard> getHandCards() {
        return handCards;
    }

    public abstract int chooseCharacterCard(LinkedList<CharacterCard> characterCards);

    public void setCharacterCard(CharacterCard characterCard) {
        this.characterCard = characterCard;
    }

    public CharacterCard getCharacterCard() {
        return characterCard;
    }

    /**
     *
     * @return null if the player chose gold, the card if the player chose handCards.
     */
    public abstract DistrictCard gainResources(int playerInex);

    /**
     * @param characterNames - the names of the characters that the player can use the ability on in the order of .
     * @param playerNum
     * @return -1 is the player did not use the ability, otherwise return the target player number.
     */
    public abstract int useAbility(ArrayList<String> characterNames, int playerNum);

    public abstract int useDistrictAbility();

    public ArrayList<DistrictCard> getCityCards() {
        return cityCards;
    }

    public int calculateScore() {
        int score = 0;
        Set<String> types = new HashSet<>();
        for (DistrictCard card : cityCards) {
            // Score points equal to the building cost of each of your districts.
            score += card.getCost();
            // Score any extra points from your unique districts.
            switch (card.getName()) {
                case "Dragon Gate":
                case "University":
                    score += 2;
                    break;
                case "Imperial Treasury":
                    score += getGoldTokens();
                    break;
                case "Map Room":
                    score += getHandCards().size();
                    break;
                case "Wishing Well":
                    for (DistrictCard card2 : cityCards) {
                        if (card2.getColour().equals("purple")) {
                            score++;
                        }
                    }
                    score--;
                    break;
            }
            types.add(card.getColour());
        }
        // If your cityCards has at least one district of each type, score 3 points.
        if (types.size() == 5) {
            score += 3;
        }
        // The player who first completed their city scores 4 points.
        if (firstCity) {
            score += 4;
        } else {
            // Any other player who completed their city scores 2 points
            if (cityCards.size() >= 8) {
                score += 2;
            }
        }
        return score;
    }

    public boolean isFirstCity() {
        return firstCity;
    }

    public void setFirstCity(boolean firstCity) {
        this.firstCity = firstCity;
    }

    public int gainExtraCoinsFromCard(String colour) {
        int coinsToGain = 0;
        for (DistrictCard card : getCityCards() ) {
            if (card.getColour().equals(colour) || card.getName().equals("School Of Magic")) {
                coinsToGain++;
            }
        }
        return coinsToGain;
    }
}
