package citadels;


import java.util.*;

public abstract class Player {
    private ArrayList<DistrictCard> cards = new ArrayList<>();
    private ArrayList<DistrictCard> city = new ArrayList<>();
    private int goldTokens = 0;
    private boolean isCrowned;
    private CharacterCard characterCard;
    private boolean isAlive = true;
    protected App app;

    public Player(boolean isCrowned, App app) {
        this.isCrowned = isCrowned;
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
        cards.add(card);
    }

    public DistrictCard getCard(int cardIndex) {
        return cards.get(cardIndex);
    }

    public ArrayList<DistrictCard> getCards() {
        return cards;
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
     * @return null if the player chose gold, the card if the player chose cards.
     */
    public abstract DistrictCard gainResources();

    /**
     *
     * @param characterNames - the names of the characters that the player can use the ability on in the order of .
     * @return -1 is the player did not use the ability, otherwise return the target player number.
     */
    public abstract int useAbility(ArrayList<String> characterNames);

    public abstract int useDistrictAbility();

    public boolean isAlive() {
        return isAlive;
    }

    public void setAlive(boolean alive) {
        isAlive = alive;
    }

    public ArrayList<DistrictCard> getCity() {
        return city;
    }
}
