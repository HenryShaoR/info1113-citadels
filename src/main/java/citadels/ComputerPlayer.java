package citadels;

import java.util.LinkedList;

public class ComputerPlayer extends Player {
    private CharacterCard characterCard;

    public ComputerPlayer(boolean isCrowned) {
        super(isCrowned);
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
                characterCard = characterCards.get(i);
                return i;
            }
        }
        throw new RuntimeException("Cannot find the intended card");
    }

    @Override
    public CharacterCard getCharacterCard() {
        return characterCard;
    }

    @Override
    public int gainResources() {
        return 0;
    }

    @Override
    public int useAbility() {
        return 0;
    }
}
