package citadels;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;

import static citadels.Util.*;

public class HumanPlayer extends Player {
    public HumanPlayer(App app) {
        super(app, 1);
    }

    @Override
    public int chooseCharacterCard(LinkedList<CharacterCard> characterCards) {
        LinkedList<String> availableCharacters = new LinkedList<>();
        availableCharacters.add(characterCards.get(0).getName());

        while (true) {
            RunCmdReturn result;
            do {
                println("Choose your character. Available characters:");
                print(characterCards.get(0).getName());
                for (int i = 1; i < characterCards.size(); i++) {
                    print(", " + characterCards.get(i).getName());
                    availableCharacters.add(characterCards.get(i).getName());
                }
                print("\n");
                result = app.runCmd(input());
            } while (result.isExecuted());

            String input = result.getInput().toLowerCase();
            for (int i = 0; i < characterCards.size(); i++) {
                if (input.equalsIgnoreCase(availableCharacters.get(i).toLowerCase())) {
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
                    println("Player %d collected %d gold from King action", playerNum, extraCoinsFromCard);
                    addGoldTokens(extraCoinsFromCard);
                }
                break;
            case "Bishop":
                extraCoinsFromCard = gainExtraCoinsFromCard("blue");
                if (extraCoinsFromCard > 0) {
                    println("Player %d collected %d gold from Bishop action", playerNum, extraCoinsFromCard);
                    addGoldTokens(extraCoinsFromCard);
                }
                break;
            case "Merchant":
                extraCoinsFromCard = gainExtraCoinsFromCard("gold") + 1;
                println("Player %d collected %d gold from Merchant action", playerNum, extraCoinsFromCard);
                addGoldTokens(extraCoinsFromCard);
                break;
            case "Architect":
                addCard(app.drawCard());
                addCard(app.drawCard());
                println("Player %d drew 2 cards for Architect action", playerNum);
                break;
            case "Warlord":
                extraCoinsFromCard = gainExtraCoinsFromCard("red");
                if (extraCoinsFromCard > 0) {
                    println("Player %d collected %d gold from Warlord action", playerNum, extraCoinsFromCard);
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
    public boolean useAbility(String param) {
        String[] decomposed = param.split(" ");
        int playerIndex;
        switch (getCharacterCard().getName()) {
            case "Magician":
                if (isAbilityUsed()) {
                    println("You cannot use this ability again in this turn.");
                    return false;
                }
                if (!decomposed[0].equalsIgnoreCase("swap") && !decomposed[0].equalsIgnoreCase("redraw")) {
                    println("Unknown action %s, type 'action' for help.", decomposed[0]);
                    return false;
                }
                if (decomposed[0].equalsIgnoreCase("swap") && decomposed.length != 2) {
                    println("Wrong number of arguments. Expected %d, Got %d.", 3, decomposed.length + 1);
                    return false;
                }
                if (decomposed[0].equalsIgnoreCase("redraw") && decomposed.length == 1) {
                    println("Too few arguments. Expected at least 3, Got 2");
                    return false;
                }
                if (decomposed[0].equalsIgnoreCase("swap")) {
                    try {
                        playerIndex = Integer.parseInt(decomposed[1]) - 1;
                        if (playerIndex < 0 || playerIndex >= app.getPlayers().size()) {
                            throw new NumberFormatException();
                        }
                        swapHandCards(app.getPlayers().get(playerIndex));
                        setAbilityUsed(true);
                        return true;
                    } catch (NumberFormatException e) {
                        println("Invalid player number. Expected a number between 1 and %d, Got %s.", app.getPlayers().size(), decomposed[1]);
                        return false;
                    }
                }

                // Use a set to remove the duplicated card IDs from the input.
                Set<DistrictCard> cardsToRedraw = new HashSet<>();
                for (int i = 1; i < decomposed.length; i++) {
                    int cardIndex;
                    try {
                        cardIndex = Integer.parseInt(decomposed[1]) - 1;
                        if (cardIndex < 0 || cardIndex >= getHandCards().size()) {
                            throw new NumberFormatException();
                        }
                        cardsToRedraw.add(getHandCards().get(cardIndex));
                    } catch (NumberFormatException e) {
                        println("Invalid card ID. Expected a number between 1 and %d, Got %s.", getHandCards().size(), decomposed[i]);
                        return false;
                    }
                }
                for (DistrictCard card : cardsToRedraw) {
                    handCards.remove(card);
                    handCards.add(app.drawCard());
                    app.discardCard(card);
                }
                setAbilityUsed(true);
                return true;
            case "Warlord":
                if (isAbilityUsed()) {
                    println("You cannot use this ability again in this turn.");
                    return false;
                }
                if (!decomposed[0].equalsIgnoreCase("destroy")) {
                    println("Unknown action %s, type 'action' for help.", decomposed[0]);
                }
                if (decomposed.length != 3) {
                    println("Wrong number of arguments. Expected %d, Got %d.", 4, decomposed.length + 1);
                    return false;
                }

                Player target;

                try {
                    playerIndex = Integer.parseInt(decomposed[1]) - 1;
                    if (playerIndex < 0 || playerIndex >= app.getPlayers().size()) {
                        throw new NumberFormatException();
                    }
                    target = app.getPlayers().get(playerIndex);
                } catch (NumberFormatException e) {
                    println("Invalid player number. Expected a number between 1 and %d, Got %s.", app.getPlayers().size(), decomposed[1]);
                    return false;
                }

                int cardIndex;
                DistrictCard card;

                if (target.getCharacterCard().getName().equalsIgnoreCase("Bishop") && target.isAlive()) {
                    println("You cannot destroy a district Bishop while the character is alive.");
                    return false;
                }

                if (target.getCityCards().size() >= 8) {
                    println("You cannot destroy a district in a city with 8 or more districts.");
                    return false;
                }

                try {
                    cardIndex = Integer.parseInt(decomposed[2]) - 1;
                    if (cardIndex < 0 || cardIndex >= target.getCityCards().size()) {
                        throw new NumberFormatException();
                    }
                    card = target.getCityCards().get(cardIndex);
                } catch (NumberFormatException e) {
                    println("Invalid card ID. Player %d has %d cards. Expected a number between 1 and %d, Got %s.", playerIndex + 1, target.getCityCards().size(), target.getCityCards().size(), decomposed[2]);
                    return false;
                }

                if (card.getName().equalsIgnoreCase("Keep")) {
                    println("The Keep cannot be destroyed by the Warlord");
                    return false;
                }

                if (card.isDestroyed()) {
                    println("The selected card is already destroyed.");
                    return false;
                }

                if (card.getCost() - 1 > getGoldTokens()) {
                    println("You cannot afford to destroy this card.");
                    return false;
                }

                card.setDestroyed(true);
                println("Destroyed %s", card.toString());

                return true;
            default:
                println("Your character does not have any special ability that requires 'action' command.");
                return false;
        }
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
        if (getBuiltCount() >= 3 || (getBuiltCount() >=1 && !getCharacterCard().getName().equalsIgnoreCase("Architect"))) {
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
        handCards.remove(card);
        cityCards.add(card);
        println("Built %s", card.toString());
        setBuiltCount(getBuiltCount() + 1);
        addGoldTokens(-card.getCost());

        verifyFirstCity();
        return true;
    }
}
