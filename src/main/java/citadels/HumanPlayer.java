package citadels;

import java.util.ArrayList;
import java.util.LinkedList;

import static citadels.Util.*;

public class HumanPlayer extends Player {
    public HumanPlayer(App app) {
        super(app, 1);
    }

    /* Abstract Methods Implementations */

    @Override
    public int chooseCharacterCard(LinkedList<CharacterCard> characterCards, ArrayList<CharacterCard> faceUpCards) {
        for (CharacterCard card : faceUpCards) {
            getFaceUpCharactersNames().add(card.getName());
        }

        LinkedList<String> availableCharacters = new LinkedList<>();
        for (CharacterCard characterCard : characterCards) {
            availableCharacters.add(characterCard.getName());
        }

        while (true) {
            RunCmdReturn result;
            do {
                println("Choose your character. Available characters:");
                print(availableCharacters.get(0));
                for (int i = 1; i < characterCards.size(); i++) {
                    print(", " + availableCharacters.get(i));
                }
                print("\n");
                result = app.runCmd(input());
            } while (result.isExecuted());

            String input = result.getInput();
            for (int i = 0; i < characterCards.size(); i++) {
                if (input.equalsIgnoreCase(availableCharacters.get(i))) {
                    setCharacterCard(characterCards.get(i));
                    return i;
                }
            }
            println("\nInvalid character. Please try again.");
        }
    }

    @Override
    public void gainResources() {
        String input;
        RunCmdReturn result;
        do {
            input = app.runCmd(input("\nCollect 2 gold or draw two cards and pick one [golds/cards]:\n> ")).getInput();
        } while (!input.equalsIgnoreCase("golds") && !input.equalsIgnoreCase("cards"));

        // input option modified to "golds" to distinguish between the "gold" command
        if (input.equalsIgnoreCase("golds")) {
            addGoldTokens(2);
            println("Player 1 received 2 gold.");
            return;
        }

        DistrictCard card1 = app.drawCard();
        DistrictCard card2 = app.drawCard();

        int cardNum;

        while (true) {
            do {
                println("Pick one of the following cards: 'collect card <option>'.");
                println("1. %s, cost: %d", card1.toString(), card1.getCost());
                println("2. %s, cost: %d", card2.toString(), card2.getCost());
                result = app.runCmd(input("Which card do you want to collect?\n> "));
            } while (result.isExecuted());

            try {
                input = result.getInput().toLowerCase();

                if (!input.startsWith("collect card ")) {
                    throw new NumberFormatException();
                }
                input = input.substring("collect card ".length());
                cardNum = Integer.parseInt(input);
                if (cardNum < 1 || cardNum > 2) {
                    throw new NumberFormatException();
                }
                break;
            } catch (NumberFormatException e) {
                // ask for input again
            }
        }

        if (cardNum == 1) {
            app.discardCard(card2);
            println("You chose card %s", card1.toString());
            addCard(card1);
        } else {
            app.discardCard(card1);
            println("You chose card %s", card2.toString());
            addCard(card2);
        }
    }

    @Override
    public int useAbility(ArrayList<String> characterNames) {
        int target = -1;
        int extraCoinsFromCard;
        String input;
        RunCmdReturn result;
        switch (getCharacterCard().getName()) {
            case "Assassin":
                while (true) {
                    do {
                        result = app.runCmd(input("\nWho do you want to kill? Choose a character from 2-%d, enter 0 to skip:\n> ", characterNames.size()));
                    } while (result.isExecuted());

                    input = result.getInput();
                    try {
                        target = Integer.parseInt(input);
                        if (target != 0 && (target < 2 || target > 8)) {
                            throw new NumberFormatException();
                        }
                        break;
                    } catch (NumberFormatException e) {
                        // ask for input again
                    }
                }

                if (target == 0) {
                    target = -1;
                    println("[WARN: Unspecified Output] You chose to not to kill anyone.");
                }
                println("You chose to kill the %s.", characterNames.get(target - 1));
                break;
            case "Thief":
                while (true) {
                    do {
                        result = app.runCmd(input("\nWho do you want to steal from? Choose a character from 3-%d, enter 0 to skip:\n> ", characterNames.size()));
                    } while (result.isExecuted());

                    input = result.getInput();
                    try {
                        target = Integer.parseInt(input);
                        if (target != 0 && (target < 3 || target > 8)) {
                            throw new NumberFormatException();
                        }
                        break;
                    } catch (NumberFormatException e) {
                        // ask for input again
                    }
                }

                if (target == 0) {
                    target = -1;
                    println("[WARN: Unspecified Output] You chose to not to steal from anyone.");
                }
                println("You chose to steal from the %s.", characterNames.get(target - 1));
                break;
            case "King":
                extraCoinsFromCard = gainExtraCoinsFromCard("yellow");
                if (extraCoinsFromCard > 0) {
                    println("Player %d collected %d gold from King action", getPlayerNum(), extraCoinsFromCard);
                    addGoldTokens(extraCoinsFromCard);
                }
                break;
            case "Bishop":
                extraCoinsFromCard = gainExtraCoinsFromCard("blue");
                if (extraCoinsFromCard > 0) {
                    println("Player %d collected %d gold from Bishop action", getPlayerNum(), extraCoinsFromCard);
                    addGoldTokens(extraCoinsFromCard);
                }
                break;
            case "Merchant":
                extraCoinsFromCard = gainExtraCoinsFromCard("gold") + 1;
                println("Player %d collected %d gold from Merchant action", getPlayerNum(), extraCoinsFromCard);
                addGoldTokens(extraCoinsFromCard);
                break;
            case "Architect":
                addCard(app.drawCard());
                addCard(app.drawCard());
                println("Player %d drew 2 cards for Architect action", getPlayerNum());
                break;
            case "Warlord":
                extraCoinsFromCard = gainExtraCoinsFromCard("red");
                if (extraCoinsFromCard > 0) {
                    println("Player %d collected %d gold from Warlord action", getPlayerNum(), extraCoinsFromCard);
                    addGoldTokens(extraCoinsFromCard);
                }
                break;
            case "Magician":
            default:
                return -1;
        }
        return target;
    }

    @Override
    public void moreActions() {
        println("Your turn.");
        if (!app.runCmd(input(), true).getInput().equalsIgnoreCase("end")) {
            moreActions();
        }
    }

    @Override
    public boolean build(String targetNum) {
        if (getBuiltCount() >= 3 || (getBuiltCount() >= 1 && !getCharacterCard().getName().equalsIgnoreCase("Architect"))) {
            println("You cannot build any more buildings in this turn.");
            return false;
        }

        int targetIndex;
        try {
            targetIndex = Integer.parseInt(targetNum) - 1;
            if (targetIndex < 0 || targetIndex > getHandCards().size()) {
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        DistrictCard card = getHandCards().get(targetIndex);
        if (card.getCost() > getGoldTokens()) {
            println("You cannot afford to build this building.");
            return false;
        }
        getHandCards().remove(card);
        getCityCards().add(card);
        println("Built %s", card.toString());
        setBuiltCount(getBuiltCount() + 1);
        addGoldTokens(-card.getCost());

        verifyFirstCity();
        return true;
    }
}
