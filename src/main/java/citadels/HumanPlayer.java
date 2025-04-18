package citadels;

import java.util.LinkedList;

import static citadels.Util.*;

public class HumanPlayer extends Player {
    private CharacterCard characterCard;

    public HumanPlayer(boolean isCrowned) {
        super(isCrowned);
    }

    @Override
    public int chooseCharacterCard(LinkedList<CharacterCard> characterCards) {
        println("Choose your character. Available characters:");
        print(characterCards.get(0).getName());
        LinkedList<String> availableCharacters = new LinkedList<>();
        availableCharacters.add(characterCards.get(0).getName());
        for (int i = 1; i < characterCards.size(); i++) {
            print(", " + characterCards.get(i).getName());
            availableCharacters.add(characterCards.get(i).getName());
        }
        println("");
        while (true) {
            String input = input().toLowerCase();
            for (int i = 0; i < characterCards.size(); i++) {
                if (input.equals(availableCharacters.get(i).toLowerCase())) {
                    characterCard = characterCards.get(i);
                    return i;
                }
            }
            println("Invalid character. Please try again.");
        }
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
