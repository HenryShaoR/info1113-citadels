package citadels;

import java.util.ArrayList;
import java.util.LinkedList;

import static citadels.Util.*;

/**
 * Represents a human player in the Citadels game.
 * Handles user input and interaction for all player actions.
 */
public class HumanPlayer extends Player {
    /**
     * Constructs a new human player.
     *
     * @param app The main game application instance
     */
    public HumanPlayer(App app) {
        super(app, 1);
    }

    /* Abstract Methods Implementations */

    /**
     * Allows the human player to choose a character card through console input.
     * Displays available characters and validates user input.
     *
     * @param characterCards List of available character cards to choose from
     * @param faceUpCards    List of face-up character cards that cannot be chosen
     * @return The index of the chosen character card
     */
    @Override
    public int chooseCharacterCard(LinkedList<CharacterCard> characterCards, ArrayList<CharacterCard> faceUpCards) {
        setFaceUpCharactersNames(new ArrayList<>());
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

    /**
     * Asks the human player to choose which resource to collect.
     */
    @Override
    public void gainResources() {
        String input;
        RunCmdReturn result;

        boolean hasObservatory = false, hasLibrary = false;
        for (DistrictCard card : getCityCards()) {
            if (card.getName().equals("Observatory")) {
                println("You drew 3 cards for Observatory action.", getPlayerNum());
                hasObservatory = true;
            }
            if (card.getName().equals("Library")) {
                println("You kept all cards drawn for Library action.", getPlayerNum());
                hasLibrary = true;
            }
        }

        do {
            input = app.runCmd(input("Collect 2 gold or draw %d cards and %s [golds/cards]:\n> ", hasObservatory ? 3 : 2, hasLibrary ? "keep all" : "pick one")).getInput();
        } while (!input.equalsIgnoreCase("golds") && !input.equalsIgnoreCase("cards"));

        // input option modified to "golds" to distinguish between the "gold" command
        if (input.equalsIgnoreCase("golds")) {
            addGoldTokens(2);
            println("Player 1 received 2 gold.");
            return;
        }

        ArrayList<DistrictCard> cards = new ArrayList<>();
        for (int i = 0; i < ((hasObservatory) ? 3 : 2); i++) {
            if (hasLibrary) {
                addCard(app.drawCard());
            } else {
                cards.add(app.drawCard());
            }
        }

        if (hasLibrary) {
            return;
        }

        int cardNum;

        while (true) {
            do {
                println("Pick one of the following cards: 'collect card <option>'.");
                for (int i = 0; i < cards.size(); i++) {
                    println("%d. %s, cost: %d", i + 1, cards.get(i).toString(), cards.get(i).getCost());
                }
                result = app.runCmd(input("Which card do you want to collect?\n> "));
            } while (result.isExecuted());

            try {
                input = result.getInput().toLowerCase();

                if (!input.startsWith("collect card ")) {
                    throw new NumberFormatException();
                }
                input = input.substring("collect card ".length());
                cardNum = Integer.parseInt(input);
                if (cardNum < 1 || cardNum > cards.size()) {
                    throw new NumberFormatException();
                }
                break;
            } catch (NumberFormatException e) {
                // ask for input again
            }
        }

        DistrictCard kept = cards.remove(cardNum - 1);
        for (DistrictCard card : cards) {
            app.discardCard(card);
        }
        println("You chose card %s", kept.toString());
        addCard(kept);
    }

    /**
     * Handles character-specific abilities for the human player.
     *
     * @param characterNames List of character names that can be targeted
     * @return -1 if ability was not used, otherwise returns the target character's rank
     */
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
                        if (target != 0 && (target < 2 || target > characterNames.size())) {
                            throw new NumberFormatException();
                        }
                        break;
                    } catch (NumberFormatException e) {
                        // ask for input again
                    }
                }

                if (target == 0) {
                    target = -1;
                    println("You chose to not to kill anyone.");
                    break;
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
                        if (target != 0 && (target < 3 || target > characterNames.size())) {
                            throw new NumberFormatException();
                        }
                        break;
                    } catch (NumberFormatException e) {
                        // ask for input again
                    }
                }

                if (target == 0) {
                    target = -1;
                    println("You chose to not to steal from anyone.");
                    break;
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

    /**
     * Handles additional actions for the human player's turn.
     */
    @Override
    public void moreActions() {
        println("Your turn.");
        if (!app.runCmd(input(), true).getInput().equalsIgnoreCase("end")) {
            moreActions();
        }
    }

    /**
     * Generates a stub instance of a human player.
     * Used for testing and JSON serialization.
     *
     * @return A new HumanPlayer instance
     */
    @Override
    public HumanPlayer generateStub() {
        return new HumanPlayer(app);
    }
}
