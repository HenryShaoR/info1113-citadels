package citadels;


import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public abstract class Player {
    private List<DistrictCard> cards = new ArrayList<>();
    private int goldTokens = 0;
    private boolean isCrowned;
    private CharacterCard characterCard;
    private boolean isAlive = true;

    public Player(boolean isCrowned) {
        this.isCrowned = isCrowned;
    }

    public void addGoldTokens(int goldTokens) {
        this.goldTokens += goldTokens;
    }

    public int getGoldTokens() {
        return goldTokens;
    }

    public void addCard(DistrictCard card) {
        cards.add(card);
    }

    public DistrictCard getCard(int cardIndex) {
        return cards.get(cardIndex);
    }

    public abstract int chooseCharacterCard(LinkedList<CharacterCard> characterCards);

    public void setCharacterCard(CharacterCard characterCard) {
        this.characterCard = characterCard;
    }

    public CharacterCard getCharacterCard() {
        return characterCard;
    }

    public abstract int gainResources();

    public abstract int useAbility();

    public abstract int useDistrictAbility();

    public boolean isAlive() {
        return isAlive;
    }

    public void setAlive(boolean alive) {
        isAlive = alive;
    }
}
