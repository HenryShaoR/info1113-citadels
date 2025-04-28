package citadels;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static citadels.Util.*;

public class App {
    private final Random rand = new Random();
    private final ArrayList<Player> players = new ArrayList<>();
    private final LinkedList<DistrictCard> districts = new LinkedList<>();
    private final LinkedList<CharacterCard> characters = new LinkedList<>();
    private final ArrayList<String> characterNames = new ArrayList<>();
    private final ArrayList<DistrictCard> allDistrictCards = new ArrayList<>();
    private final Stack<DistrictCard> destroyed = new Stack<>();
    private boolean debug = false;
    private int playerNum;
    private int characterNum = 0;
    private int crowedPlayer;
    private int endCondition = 8;
    private Player currentPlayer;
    private CharacterCard currentCharacter;
    private boolean executable = false;


    public App() {
        try {
            readFiles();
        } catch (RuntimeException e) {
            System.exit(1);
        }
        while (true) {
            try {
                initialize();
                break;
            } catch (IndexOutOfBoundsException e) {
                println("Fail to Run Command. Game is not Initialised Yet.");
            }
        }
        newRound();
        findWinner();
    }

    public static void main(String[] args) {
        new App();
    }

    /* Input Processing */

    public RunCmdReturn runCmd(String input, boolean enableHelp) {
        ArrayList<DistrictCard> cards;
        boolean executed = true;

        switch (input.toLowerCase()) {
            case "t":
            case "end":
                break;
            case "hand":
                println("You have %d gold. Cards in hand:", players.get(0).getGoldTokens());
                cards = players.get(0).getHandCards();
                for (int i = 0; i < cards.size(); i++) {
                    println("%d. %s, cost: %d", i + 1, cards.get(i).toString(), cards.get(i).getCost());
                }
                break;
            case "gold":
                println("You have %d gold.", players.get(0).getGoldTokens());
                break;
            case "all":
                for (int i = 0; i < playerNum; i++) {
                    StringBuilder city = new StringBuilder();
                    for (DistrictCard card : players.get(i).getCityCards()) {
                        city.append(card.toString()).append(", ");
                    }
                    if (city.length() > 0) {
                        city.delete(city.length() - 2, city.length());
                    }
                    println("Player %d%s: cards=%d gold=%d city=%s", i + 1, (i == 0) ? " (you)" : "", players.get(i).getHandCards().size(), players.get(i).getGoldTokens(), city.toString());
                }
                break;
            case "debug":
                debug = !debug;
                if (debug) {
                    println("Enabled debug mode. You can now see all player’s hands.");
                } else {
                    println("Disabled debug mode. You cannot see any player’s hands.");
                }
                break;
            case "help":
                enableHelp = true;
            default:
                String param;
                int target = 1;
                String originalInput = input;
                input = input.toLowerCase();
                if (input.startsWith("citadel") || input.startsWith("list") || input.startsWith("city")) {
                    if (input.contains(" ")) {
                        param = input.split(" ", 2)[1];
                        try {
                            target = Integer.parseInt(param);
                            if (target < 1 || target > playerNum) {
                                throw new NumberFormatException();
                            }
                        } catch (NumberFormatException e) {
                            executed = false;
                            break;
                        }
                    }

                    println("Player %d has built:", target);
                    for (DistrictCard card : players.get(target - 1).getCityCards()) {
                        println("%s (%s), points: %d", card.getName(), card.getColour(), card.getCost());
                    }
                    break;
                }

                if (input.startsWith("info")) {
                    if (input.contains(" ")) {
                        param = input.split(" ", 2)[1];
                    } else {
                        executed = false;
                        break;
                    }

                    ArrayList<Card> allCards = new ArrayList<>();
                    allCards.addAll(characters);
                    allCards.addAll(allDistrictCards);

                    for (Card card : allCards) {
                        if (card.getName().equalsIgnoreCase(param)) {
                            println(card.getAbility());
                            break;
                        }
                    }
                    break;
                }

                if (input.startsWith("action")) {
                    if (!executable) {
                        println("You cannot perform actions outside your turn.");
                        executed = false;
                        break;
                    }
                    if (input.contains(" ")) {
                        param = input.split(" ", 2)[1];
                        executed = currentPlayer.getCharacterCard().useAbility(currentPlayer, param);
                    } else {
                        switch (currentCharacter.getName()) {
                            case "Assassin":
                            case "Thief":
                                println("Your character does not have any special ability that requires 'action' command.");
                                println("You will be prompted to select your target at the beginning of your turn.");
                                break;
                            case "Magician":
                                println("You can use:");
                                println("1. 'action swap <player number>'  to swap their hand with the given player.");
                                println("2. 'action redraw <id1,id2,id3,...>' to choose to discard the given number of district cards from their hand and redraw them from the deck, where id1, id2 etc are the positions of the cards in your hand.");
                                break;
                            case "Warlord":
                                println("You can use:");
                                println("1. 'action destroy <player number> <id>' to destroy a card from the player's city, where id is the position of the card in the city.");
                                break;
                            default:
                                println("Your character does not have any special ability that requires 'action' command.");
                                println("You will automatically collect the bonus resources at the beginning of your turn.");
                                break;
                        }
                    }
                    break;
                }

                if (input.startsWith("build")) {
                    if (!executable) {
                        println("You cannot build outside your turn.");
                        executed = false;
                        break;
                    }
                    if (input.contains(" ")) {
                        param = input.split(" ", 2)[1];
                    } else {
                        executed = false;
                        break;
                    }
                    executed = currentPlayer.build(param);
                    break;
                }

                if (input.startsWith("card") && !input.equals("cards")) {
                    if (!executable) {
                        println("You cannot perform purple card special abilities outside your turn.");
                        executed = false;
                        break;
                    }
                    if (input.contains(" ")) {
                        String[] splitInput = input.split(" ", 3);
                        String cardName = splitInput[1].replace("_", " ");
                        param = "";
                        if (splitInput.length == 3) {
                            param = splitInput[2];
                        }
                        DistrictCard targetCard = null;
                        for (DistrictCard card : currentPlayer.getCityCards()) {
                            if (card.getName().equalsIgnoreCase(cardName)) {
                                targetCard = card;
                                break;
                            }
                        }
                        if (targetCard == null) {
                            println("Cannot find the card %s, because either the card name does not exists or you have not built it yet.", cardName);
                            println("Tip: replace spaces in your card name with underscores (_).");
                            executed = false;
                            break;
                        }
                        executed = targetCard.useAbility(currentPlayer, param);
                    } else {
                        println("Please specify a card to use its special ability.");
                        println("Use 'card <purple_card_name> help' or 'card <purple_card_name> ?' to see how to perform the character's special ability.");
                        executed = false;
                    }
                    break;
                }

                if (input.startsWith("save")) {
                    if (input.contains(" ")) {
                        param = input.split(" ", 2)[1];
                    } else {
                        executed = false;
                        break;
                    }
                    if (!param.endsWith(".json")) {
                        param += ".json";
                    }
                    println("Saving to %s...", param);
                    break;
                }

                if (input.startsWith("load")) {
                    if (input.contains(" ")) {
                        param = input.split(" ", 2)[1];
                    } else {
                        executed = false;
                        break;
                    }
                    if (!param.endsWith(".json")) {
                        param += ".json";
                    }
                    println("Loading from %s...", param);
                    break;
                }

                if (enableHelp) {
                    println("\n\n====================================================================================");
                    println("Available commands:");
                    println("t          : processes turn");
                    println("end        : Ends your turn");
                    println("cls        : clear the screen");
                    println("hand       : shows cards in hand");
                    println("gold [p]   : shows gold of a player");
                    println("all        : shows all current game info");
                    println("citadel/list/city : shows districts built by a player");
                    println("build <place in hand> : Builds a building into your city");
                    println("info       : show information about a character or building");
                    println("action     : Gives info about your special action and how to perform it");
                    println("card <purple_card_name> {parameters}: Use your built purple card's special ability");
                    println("====================================================================================\n\n");
                } else {
                    executed = false;
                }
                break;
        }
        return new RunCmdReturn(input, executed);
    }

    public RunCmdReturn runCmd(String input) {
        return runCmd(input, false);
    }

    /* Initialisation Methods */

    private void readFiles() throws RuntimeException {
        // Read District Cards
        try (InputStream inputStream = this.getClass().getResourceAsStream("cards.tsv")) {
            assert inputStream != null;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                reader.readLine(); // Skip header
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] data = line.split("\t");
                    int quantity = Integer.parseInt(data[1]);
                    for (int i = 0; i < quantity; i++) {
                        districts.add(new DistrictCard(this, data));
                        allDistrictCards.add(new DistrictCard(this, data));
                    }
                }
            }
        } catch (IOException | AssertionError e) {
            println("Error reading cards.tsv");
            throw new RuntimeException(e);
        }

        // Read Character Cards
        try (InputStream inputStream = this.getClass().getResourceAsStream("characters.tsv")) {
            assert inputStream != null;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                String line;
                int i = 0;
                while ((line = reader.readLine()) != null) {
                    String[] data = line.split("\t");
                    characters.add(new CharacterCard(this, data[0], data[1], ++i));
                    characterNames.add(data[0]);
                    characterNum++;
                }
            }
        } catch (IOException | AssertionError e) {
            println("Error reading characters.tsv");
            throw new RuntimeException(e);
        }
    }

    private void initialize() throws IndexOutOfBoundsException {
        do {
            RunCmdReturn result = runCmd(input("Enter how many players [4-7]:\n> "));
            if (result.isExecuted()) {
                continue;
            }
            String input = result.getInput();
            try {
                playerNum = Integer.parseInt(input);
                if (playerNum < 4 || playerNum > 7 || input.length() > 1) {
                    println("Please enter a number between 4 and 7");
                } else {
                    break;
                }
            } catch (NumberFormatException e) {
                println("Please enter a number between 4 and 7");
            }
        } while (true);

        println("Shuffling deck...");
        Collections.shuffle(districts);

        println("Adding characters...");
        crowedPlayer = rand.nextInt(playerNum);
        players.add(new HumanPlayer(this));
        for (int i = 1; i < playerNum; i++) {
//        for (int i = 0; i < playerNum; i++) {
            players.add(new ComputerPlayer(this, i + 1));
        }

        println("Dealing cards...");
        for (Player player : players) {
            player.addGoldTokens(2);
            for (int i = 0; i < 4; i++) {
                player.addCard(districts.poll());
            }
        }

        println("Starting Citadels with %d players...\nYou are player 1", playerNum);

        println("Player %d is the crowned player and goes first.", crowedPlayer + 1);
        String input;
        do {
            input = runCmd(input("Press t to process turns\n> "), true).getInput();
        } while (!input.equals("t"));
    }

    /* Gameplay Methods */

    /**
     * Character Selection Phase
     */
    private void CSP() {
        println("================================");
        println("SELECTION PHASE");
        println("================================");
        int faceUpCount = Math.max(0, 6 - playerNum);
        CharacterCard faceDownCard;
        ArrayList<CharacterCard> faceUpCards;
        LinkedList<CharacterCard> remainingCards;
        while (true) {
            remainingCards = new LinkedList<>(characters);
            Collections.shuffle(remainingCards);
            // Discard a card facing down
            faceDownCard = remainingCards.poll();
            println("A mystery character was removed.");
            // Discard cards facing up
            faceUpCards = new ArrayList<>();
            boolean removedKing = false;
            for (int i = 0; i < faceUpCount; i++) {
                CharacterCard faceUpCard = remainingCards.poll();
                assert faceUpCard != null;
                println("%s was removed.", faceUpCard.getName());
                // Cannot discard king
                if (faceUpCard.getName().equals("King")) {
                    println("The King cannot be visibly removed, trying again..");
                    removedKing = true;
                    break;
                }
                // Move the cards into the facing up pile
                faceUpCards.add(faceUpCard);
            }
            // Print a new line to separate each attempt
            print("\n");
            if (!removedKing) {
                break;
            }
        }
        // Begin to select the character one by one, starting from the crowned player
        int currentPlayer = crowedPlayer;
        do {
            // Handle the 7th player
            if (remainingCards.size() == 1) {
                remainingCards.add(faceDownCard);
                faceDownCard = null;
            }

            // Reset the players
            players.get(currentPlayer).setBuiltCount(0);
            players.get(currentPlayer).setAbilityUsed(false);
            players.get(currentPlayer).setAlive(true);

            // Choose a character
            final int chosenCardIndex = players.get(currentPlayer).chooseCharacterCard(remainingCards, faceUpCards);
            players.get(currentPlayer).setCharacterCard(remainingCards.get(chosenCardIndex));

            // Prepare to move to the next player
            remainingCards.remove(chosenCardIndex);
            RunCmdReturn result = runCmd(input("Player %d chose a character.\n> ", currentPlayer + 1));

            // Prompt for moving to the next player
            while (!result.getInput().equals("t")) {
                if (currentPlayer != 0 && !result.isExecuted()) {
                    println("It is not your turn. Press t to continue with other player turns.");
                    result = runCmd(input());
                } else {
                    result = runCmd(input("Player %d chose a character.\n> ", currentPlayer + 1));
                }
            }

            // Move to the next player
            currentPlayer = (currentPlayer + 1) % playerNum;
        } while (currentPlayer != crowedPlayer);
    }

    /**
     * Turn Phase
     */
    private void TP() {
        println("Character choosing is over, action round will now begin.");
        println("================================");
        println("TURN PHASE");
        println("================================");
        ArrayList<ArrayList<String>> actions = new ArrayList<>();
        for (int i = 0; i < characterNum; i++) {
            actions.add(new ArrayList<>());
        }
        for (int i = 0; i < characterNum; i++) {
            currentCharacter = characters.get(i);
            println("%d: %s", i + 1, characters.get(i).getName());
            boolean playerFound = false;
            for (int j = 0; j < playerNum; j++) {
                currentPlayer = players.get(j);
                if (players.get(j).getCharacterCard().getName().equals(characterNames.get(i))) {
                    playerFound = true;
                    println("Player %d is the %s", j + 1, currentCharacter.getName());

                    // The King becomes the crowned player
                    if (currentCharacter.getName().equals("King")) {
                        // Throne Room ability
                        if (crowedPlayer != j) {
                            for (int k = 0; k < playerNum; k++) {
                                boolean throneRoomFound = false;
                                for (DistrictCard card : players.get(k).getCityCards()) {
                                    if (card.getName().equals("Throne Room")) {
                                        println("The Crowned switches players, Player %d received 1 gold for Throne Room special ability.", k + 1);
                                        players.get(k).addGoldTokens(1);
                                        throneRoomFound = true;
                                        break;
                                    }
                                }
                                if (throneRoomFound) {
                                    break;
                                }
                            }
                        }
                        crowedPlayer = j;
                    }

                    // Skip if the player is killed
                    if (actions.get(i).contains("assassinated")) {
                        currentPlayer.setAlive(false);

                        // Hospital ability
                        boolean hasHospital = false;
                        for (DistrictCard card : currentPlayer.getCityCards()) {
                            if (card.getName().equals("Hospital")) {
                                println("Player %d was assassinated.", j + 1);
                                println("Player %d can gather resources because of the Hospital's special ability.", j + 1);
                                currentPlayer.gainResources();
                                hasHospital = true;
                                break;
                            }
                        }
                        if (!hasHospital) {
                            println("Player %d loses their turn because they were assassinated.", j + 1);
                        }
                        break;
                    }

                    // Transfer gold tokens if the player is stolen
                    if (actions.get(i).contains("stolen")) {
                        println("The Thief steals %d gold from the %s (Player %d).", currentPlayer.getGoldTokens(), currentCharacter.getName(), j + 1);

                        for (Player player : players) {
                            if (player.getCharacterCard().getName().equals("Thief")) {
                                player.addGoldTokens(currentPlayer.getGoldTokens());
                                currentPlayer.setGoldTokens(0);
                                break;
                            }
                        }
                    }

                    // If it is the human player
                    if (j == 0) {
                        executable = true;
                        println("\nYour turn.");
                    }

                    // Use special ability
                    int targetNum = currentPlayer.useAbility(characterNames);

                    // Handle the special ability
                    if (targetNum != -1 && currentCharacter.getName().equals("Assassin")) {
                        actions.get(targetNum - 1).add("assassinated");
                    } else if (targetNum != -1 && currentCharacter.getName().equals("Thief")) {
                        actions.get(targetNum - 1).add("stolen");
                    }

                    // Gain resources
                    currentPlayer.gainResources();

                    // Prompt for more user inputs
                    currentPlayer.moreActions();

                    // Poor House ability
                    if (currentPlayer.getGoldTokens() == 0) {
                        for (DistrictCard card : currentPlayer.getCityCards()) {
                            if (card.getName().equals("Poor House")) {
                                currentPlayer.addGoldTokens(1);
                                println("Player %d received 1 gold token from Poor House special ability.");
                                break;
                            }
                        }
                    }

                    // Park ability
                    if (currentPlayer.getHandCards().isEmpty()) {
                        for (DistrictCard card : currentPlayer.getCityCards()) {
                            if (card.getName().equals("Park")) {
                                currentPlayer.addCard(drawCard());
                                currentPlayer.addCard(drawCard());
                                println("Player %d drew 2 cards from Poor House special ability.");
                                break;
                            }
                        }
                    }

                    executable = false;

                    // Debug statements
                    if (j != 0 && debug) {
                        StringBuilder hand = new StringBuilder();
                        for (DistrictCard card : players.get(j).getHandCards()) {
                            hand.append(card.toString()).append(", ");
                        }
                        if (hand.length() > 0) {
                            hand.delete(hand.length() - 2, hand.length());
                        }
                        println("Debug: %s", hand.toString());
                    }
                    break;
                }
            }
            if (!playerFound) {
                println("No one is the %s.", currentCharacter.getName());
            }
            print("\n");
        }
    }

    private void findWinner() {
        int winner = -1, maxScore = -1;
        for (int i = 0; i < playerNum; i++) {
            int score = players.get(i).calculateScore();
            if (score > maxScore || (score == maxScore && players.get(i).getCharacterCard().getRank() > players.get(winner).getCharacterCard().getRank())) {
                winner = i;
                maxScore = score;
            }
        }
        println("\n\nCongratulation to Player %d, You Won With a Score of %d.", winner + 1, maxScore);
    }

    private void newRound() {
        CSP();
        TP();
        for (Player player : players) {
            if (player.getCityCards().size() >= endCondition) {
                return;
            }
        }
        println("Everyone is done, new round!");
        newRound();
    }

    /* Getters, Setters, and Helpers */

    public LinkedList<DistrictCard> getCardDeck() {
        return districts;
    }

    public void addDestroyed(DistrictCard card) {
        destroyed.push(card);
    }

    public DistrictCard recoverLastDestroyed() {
        return destroyed.pop();
    }

    public boolean isDestroyed(DistrictCard card) {
        return destroyed.contains(card);
    }

    public void discardCard(DistrictCard card) {
        districts.add(card);
    }

    public DistrictCard drawCard() {
        // TODO: no more cards case.
        return districts.poll();
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public void setEndCondition(int endCondition) {
        this.endCondition = endCondition;
    }
}
