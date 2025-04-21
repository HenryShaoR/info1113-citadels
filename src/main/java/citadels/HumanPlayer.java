package citadels;

import java.util.ArrayList;
import java.util.LinkedList;

import static citadels.Util.*;

public class HumanPlayer extends Player {
    public HumanPlayer(boolean isCrowned, App app) {
        super(isCrowned, app);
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
    public DistrictCard gainResources() {
        String input;
        do {
            input = input("Collect 2 gold or draw two cards and pick one [gold/cards]:\n> ");
        } while (!input.equals("gold") && !input.equals("cards"));

        if (input.equals("gold")) {
            return null;
        }

        DistrictCard card1 = app.drawCard();
        DistrictCard card2 = app.drawCard();

        println("Pick one of the following cards: 'collect card <option>'.");
        println("1. %s, cost: %d", card1.toString(), card1.getCost());
        println("2. %s, cost: %d", card2.toString(), card2.getCost());
        while (!(input = input()).equals("1") && !(input = input()).equals("2")) {
            println("Invalid input. Please try again.");
        }
        if (input.equals("1")) {
            app.discardCard(card2);
            println("You chose card %s", card1.toString());
            return card1;
        }
        app.discardCard(card1);
        println("You chose card %s", card2.toString());
        return card2;
    }

    @Override
    public int useAbility(ArrayList<String> characterNames) {
        int target = -1;
        String input;
        switch (getCharacterCard().getName()) {
            case "Assassin":
                println("Who do you want to kill? Choose a character from 2-8:");
                while (!app.runCmd(input = input()).equals("t")) {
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
                println("You chose to kill the %s.", characterNames.get(target - 1));
                break;
            case "Thief":
                println("Who do you want to steal from? Choose a character from 3-8:");
                while (!app.runCmd(input = input()).equals("t")) {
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
                println("You chose to steal from the %s.", app.getPlayers().get(target - 1).getCharacterCard().getName());
                break;
            case "Magician":
            case "King":
            case "Bishop":
            case "Merchant":
            case "Architect":
            case "Warlord":
                break;
            default:
                return -1;
        }
        return target;
    }


    public int useDistrictAbility() {
        return 0;
    }
}
