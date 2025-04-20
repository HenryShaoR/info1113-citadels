package citadels;

import java.util.LinkedList;

import static citadels.Util.*;

public class HumanPlayer extends Player {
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
                    setCharacterCard(characterCards.get(i));
                    return i;
                }
            }
            println("Invalid character. Please try again.");
        }
    }

    @Override
    public int gainResources() {

        return 0;
    }

    @Override
    public int useAbility() {
//        /*
//        {
//            "not used": 0,
//            "kill": 1,
//            "steal": 2,
//            "swap": 3,
//            "redraw": 4,
//            "bishop": 5,
//            "merchant": 6,
//            "architect": 7,
//            "destroy": 8
//        }
//         */
//        int ability = -1;
        int target = -1;
        String input;
        switch (getCharacterCard().getName()) {
            case "Assassin":
                println("Who do you want to kill? Choose a character from 2-8:");
                while (!(input = input()).equals("t")) {
                    try {
                        target = Integer.parseInt(input);
                        if (target < 2 || target > 8) {
                            throw new NumberFormatException();
                        }
                        break;
                    } catch (NumberFormatException e) {
                        println("[WARN: Unspecified Output] Invalid input. Please try again.");
                    }
                }
                break;
            case "Thief":
                println("Who do you want to steal from? Choose a character from 3-8:");
                while (!(input = input()).equals("t")) {
                    try {
                        target = Integer.parseInt(input);
                        if (target < 3 || target > 8) {
                            throw new NumberFormatException();
                        }
                        break;
                    } catch (NumberFormatException e) {
                        println("[WARN: Unspecified Output] Invalid input. Please try again.");
                    }
                }
                break;
            case "Magician":
                break;

        }
        return target;
    }

    public int useDistrictAbility() {
        return 0;
    }
}
