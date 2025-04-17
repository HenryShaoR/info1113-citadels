package citadels;


import java.util.ArrayList;
import java.util.List;

public abstract class Player {
    private List<DistrictCard> cards = new ArrayList<>();
    private int goldTokens = 0;
    private boolean isCrowned = false;
    private ArrayList<CharacterCard> characterCards;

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

    public abstract int pickCharacterCard();

    public abstract int gainResources();

    public abstract int useAbility();
}
