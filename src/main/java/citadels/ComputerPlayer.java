package citadels;

import java.util.ArrayList;
import java.util.LinkedList;

public class ComputerPlayer extends Player {
    public ComputerPlayer(boolean isCrowned, App app) {
        super(isCrowned, app);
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

    @Override
    public DistrictCard gainResources() {
        return null;
    }

    @Override
    public int useAbility(ArrayList<String> characterNames) {
        return -1;
    }

    public int useDistrictAbility() {
        return 0;
    }
}
