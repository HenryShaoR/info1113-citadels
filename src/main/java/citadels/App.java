package citadels;

import processing.data.JSONObject;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static citadels.Util.*;
import static processing.core.PApplet.loadJSONObject;

/**
 * Main application class for the Citadels game.
 */
public class App implements GameObject {
    /** List of character names available in the game */
    private final ArrayList<String> characterNames = new ArrayList<>();
    /** List of all district cards available in the game */
    private final ArrayList<DistrictCard> districts = new ArrayList<>();
    /** List of all character cards available in the game */
    private final LinkedList<CharacterCard> characters = new LinkedList<>();
    /** Deck of district cards for drawing */
    private final LinkedList<DistrictCard> deck = new LinkedList<>();
    /** List of players participating in the game */
    private final ArrayList<Player> players = new ArrayList<>();
    /** Stack of district cards that have been destroyed by the Warlord */
    private final Stack<DistrictCard> destroyed = new Stack<>();
    /** Stub character card for JSON serialization */
    private final CharacterCard stubCharacterCard = new CharacterCard(this, "", "", 0);
    /** Stub district card for JSON serialization */
    private final DistrictCard stubDistrictCard = new DistrictCard(this, new String[]{"", "", "", "0"});
    /** Stub computer player for JSON serialization */
    private final ComputerPlayer stubComputerPlayer = new ComputerPlayer(this, 0);
    /** Character cards remaining in the selection phase */
    private LinkedList<CharacterCard> remainingCharacterCards = new LinkedList<>();
    /** Character cards that are face up and visible to all players */
    private ArrayList<CharacterCard> faceUpCards = new ArrayList<>();
    /** Flag for debug mode that shows additional information */
    private boolean debug = false;
    /** Flag indicating if player actions are currently allowed */
    private boolean executable = false;
    /** Flag indicating if a character ability has been used in the current turn */
    private boolean abilityUsed = false;
    /** Flag indicating if resources have been collected in the current turn */
    private boolean resourceCollected = false;
    /** Index of the player who starts the selection phase */
    private int startingIndex = 0;
    /** Number of players in the game */
    private int playerNum;
    /** Number of character cards in the game */
    private int characterNum = 0;
    /** Index of the player who holds the crown */
    private int crowedPlayer;
    /** Number of districts required to end the game */
    private int endCondition = 8;
    /** Current phase of the game (init, selection, turn) */
    private String currentPhase = "init";
    /** Reference to the player whose turn it currently is */
    private Player currentPlayer;
    /** Reference to the character card that is currently active */
    private CharacterCard currentCharacter;
    /** Reference to the character card that is face down during selection */
    private CharacterCard faceDownCard;

    /**
     * Constructs a new game instance and runs the main game loop.
     * Initializes game components, starts the rounds, and determines the winner.
     */
    public App() {
        try {
            readFile("cards.tsv");
            readFile("characters.tsv");
            while (true) {
                try {
                    initialise();
                    break;
                } catch (IndexOutOfBoundsException e) {
                    println("Fail to Run Command. Game is not Initialised Yet.");
                }
            }
            newRound();
            findWinner();
        } catch (ExitException e) {
            println(e.getMessage());
        }
    }

    /**
     * Constructs a game instance for testing purposes.
     * Loads a test case and executes a series of instructions.
     *
     * @param testcaseFilename The JSON file containing the test case setup
     * @param instructions List of commands to execute
     * @param results List to store the results of executed commands
     */
    public App(String testcaseFilename, ArrayList<String> instructions, ArrayList<RunCmdReturn> results) {
        loadJSON(loadJSONObject(new File("testcases/" + testcaseFilename)));
        for (String instruction : instructions) {
            results.add(runCmd(instruction));
        }
    }

    /**
     * Entry point for the Citadels game application.
     * Creates a new game instance to start the game.
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        new App();
    }

    /* Input Processing */

    /**
     * Processes a game command with optional help display.
     *
     * @param input The command to process
     * @param enableHelp Whether to show help information for commands
     * @return A RunCmdReturn object containing the command result
     */
    public RunCmdReturn runCmd(String input, boolean enableHelp) {
        ArrayList<DistrictCard> cards;
        boolean executed = true;

        switch (input.toLowerCase()) {
            case "t":
            case "end":
                break;
            case "cls":
                for (int i = 0; i < 100; i++) {
                    println("");
                }
                break;
            case "exit":
            case "quit":
                throw new ExitException();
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
                    println("Enabled debug mode. You can now see all player's hands.");
                } else {
                    println("Disabled debug mode. You cannot see any player's hands.");
                }
                break;
            case "help":
                enableHelp = true;
            default:
                String param;
                int target = 1;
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
                    allCards.addAll(districts);

                    executed = false;
                    for (Card card : allCards) {
                        if (card.getName().equalsIgnoreCase(param)) {
                            executed = true;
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
                    println("\n\n\nSaving to '%s'...", param);
                    executed = save(param);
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
                    println("\n\n\nLoading from %s...", param);
                    load(param);
                    executed = false;  // If after loading, it returns here <=> the load does not throw an exit exception <=> failed to load the file
                    break;
                }

                if (enableHelp) {
                    println("\n\n====================================================================================");
                    println("Available commands:");
                    println("t          : processes turn");
                    println("end        : ends your turn");
                    println("cls        : clear the screen");
                    println("hand       : shows cards in hand");
                    println("gold [p]   : shows gold of a player");
                    println("all        : shows all current game info");
                    println("build <place in hand> : Builds a building into your city");
                    println("citadel/list/city [p] : shows districts built by a player");
                    println("exit/quit  : leave the game; all unsaved progress will be lost");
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

    /**
     * Processes a game command without help display.
     * Shorthand method that calls runCmd with enableHelp set to false.
     * 
     * @param input The command to process
     * @return A RunCmdReturn object containing the command result
     */
    public RunCmdReturn runCmd(String input) {
        return runCmd(input, false);
    }

    /* Game Saver and Loader */

    /**
     * Saves the current game state to a file.
     * Serializes the game state to JSON and writes it to the specified file.
     * 
     * @param filename The file to save the game state to
     * @return true if save was successful, false otherwise
     */
    private boolean save(String filename) {
        JSONObject game = exportJSON();

        try (FileWriter file = new FileWriter(filename)) {
            file.write(game.toString());
            println("\nSuccessfully saved to '%s'.\n\n\n", filename);
            return true;
        } catch (IOException e) {
            println("\nCannot save to '%s'. Check if the filename is valid and if you have the permission to access the file.\n\n\n", filename);
            return false;
        }
    }

    /**
     * Loads a game state from a file.
     * Deserializes the game state from JSON and resumes the game from the loaded state.
     * 
     * @param filename The file to load the game state from
     */
    private void load(String filename) {
        try {
            File file = new File(filename);
            if (!file.exists()) {
                throw new FileNotFoundException(filename);
            }
            loadJSON(loadJSONObject(file));
        } catch (FileNotFoundException e) {
            println("\nCannot load '%s'. File not found\n\n\n", filename);
            return;
        }

        println("\nGame loaded from '%s'.\n\n\n", filename);

        // Move to the correct stage of the game
        switch (currentPhase) {
            case "init":
                if (playerNum == 0) {
                    while (true) {
                        try {
                            initialise();
                            break;
                        } catch (IndexOutOfBoundsException e) {
                            println("Fail to Run Command. Game is not Initialised Yet.");
                        }
                    }
                }
                // Skip the init if the game has initialised but hasn't proceeded to the CSP yet.
            case "selection":
                CSP();
            case "turn":
                TP();
                for (Player player : players) {
                    if (player.getCityCards().size() >= endCondition) {
                        findWinner();
                        throw new ExitException();
                    }
                }
                println("Everyone is done, new round!");
                newRound();
                findWinner();
                throw new ExitException();
        }
    }

    /**
     * Exports the game state to a JSON object.
     * Serializes all game components including cards, players, and game state flags.
     * 
     * @return JSONObject containing the serialized state of the game
     */
    @Override
    public JSONObject exportJSON() {
        JSONObject game = new JSONObject();

        game.setJSONArray("characters", toJSONArray(characters));
        game.setJSONArray("deck", toJSONArray(deck));
        game.setJSONArray("players", toJSONArray(players));
        game.setJSONArray("destroyed", toJSONArray(destroyed));
        game.setJSONArray("remainingCharacterCards", toJSONArray(remainingCharacterCards));
        game.setJSONArray("faceUpCards", toJSONArray(faceUpCards));

        game.setBoolean("debug", debug);
        game.setBoolean("executable", executable);
        game.setBoolean("abilityUsed", abilityUsed);
        game.setBoolean("resourceCollected", resourceCollected);
        game.setInt("startingIndex", startingIndex);
        game.setInt("playerNum", playerNum);
        game.setInt("crowedPlayer", crowedPlayer);
        game.setInt("endCondition", endCondition);

        game.setString("currentPhase", currentPhase);

        if (currentPlayer != null) {
            game.setJSONObject("currentPlayer", currentPlayer.exportJSON());
        }
        if (currentCharacter != null) {
            game.setJSONObject("currentCharacter", currentCharacter.exportJSON());
        }
        if (faceDownCard != null) {
            game.setJSONObject("faceDownCard", faceDownCard.exportJSON());
        }

        return game;
    }

    /**
     * Loads the game state from a JSON object.
     * Deserializes all game components and restores the game state.
     * 
     * @param obj JSONObject containing the state to load
     */
    @Override
    public void loadJSON(JSONObject obj) {
        // If the game is not initialised yet, always put the human player as the first player.
        // Then edit the human player and edit/add computer players later.
        if (players.isEmpty()) {
            players.add(new HumanPlayer(this));
        }

        loadJSONArray(obj.getJSONArray("characters"), characters, stubCharacterCard);
        loadJSONArray(obj.getJSONArray("deck"), deck, stubDistrictCard);
        loadJSONArray(obj.getJSONArray("players"), players, stubComputerPlayer);
        loadJSONArray(obj.getJSONArray("destroyed"), destroyed, stubDistrictCard);
        loadJSONArray(obj.getJSONArray("remainingCharacterCards"), remainingCharacterCards, stubCharacterCard);
        loadJSONArray(obj.getJSONArray("faceUpCards"), faceUpCards, stubCharacterCard);

        debug = obj.getBoolean("debug");
        executable = obj.getBoolean("executable");
        abilityUsed = obj.getBoolean("abilityUsed");
        resourceCollected = obj.getBoolean("resourceCollected");
        startingIndex = obj.getInt("startingIndex");
        playerNum = obj.getInt("playerNum");
        crowedPlayer = obj.getInt("crowedPlayer");
        endCondition = obj.getInt("endCondition");

        currentPhase = obj.getString("currentPhase");

        JSONObject currentPlayer = obj.getJSONObject("currentPlayer");
        JSONObject currentCharacter = obj.getJSONObject("currentCharacter");
        JSONObject faceDownCard = obj.getJSONObject("faceDownCard");

        if (currentPlayer != null) {
            int currentPlayerNum = currentPlayer.getInt("playerNum");
            for (Player player : players) {
                if (player.getPlayerNum() == currentPlayerNum) {
                    this.currentPlayer = player;
                }
            }
        } else {
            this.currentPlayer = null;
        }

        if (currentCharacter != null) {
            int currentCharacterRank = currentCharacter.getInt("rank");
            for (CharacterCard card : characters) {
                if (card.getRank() == currentCharacterRank) {
                    this.currentCharacter = card;
                }
            }
        } else {
            this.currentCharacter = null;
        }

        if (faceDownCard != null) {
            int faceDownCardNum = faceDownCard.getInt("rank");
            for (CharacterCard card : characters) {
                if (card.getRank() == faceDownCardNum) {
                    this.faceDownCard = card;
                }
            }
        } else {
            this.faceDownCard = null;
        }
    }

    /**
     * Not supported for App class.
     * 
     * @return Never returns, always throws RuntimeException
     * @throws RuntimeException Always thrown as App class cannot be generated as a stub
     */
    @Override
    public App generateStub() {
        throw new RuntimeException("Cannot generate stub for App");
    }

    /* Initialisation Methods */
    
    /**
     * Reads and processes game data files.
     * Loads district and character cards from TSV files.
     * 
     * @param filename The TSV file to read (cards.tsv or characters.tsv)
     */
    protected void readFile(String filename) {
        try (InputStream inputStream = this.getClass().getResourceAsStream(filename)) {
            if (inputStream == null) {
                throw new IOException("Cannot read file " + filename);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                if (filename.equals("cards.tsv")) {
                    reader.readLine(); // Skip header
                }
                String line;
                int i = 0;
                while ((line = reader.readLine()) != null) {
                    String[] data = line.split("\t");
                    if (filename.equals("cards.tsv")) {
                        int quantity = Integer.parseInt(data[1]);
                        for (i = 0; i < quantity; i++) {
                            deck.add(new DistrictCard(this, data));
                            districts.add(new DistrictCard(this, data));
                        }
                    } else {
                        characters.add(new CharacterCard(this, data[0], data[1], ++i));
                        characterNames.add(data[0]);
                        characterNum++;
                    }
                }
            }
        } catch (IOException e) {
            //
        }
    }

    /**
     * Initializes the game state.
     * Sets up players, shuffles decks, and deals initial cards.
     * Prompts the user for the number of players and sets up the game accordingly.
     * 
     * @throws IndexOutOfBoundsException if initialization fails
     */
    private void initialise() throws IndexOutOfBoundsException {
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
        Collections.shuffle(deck, getRand());

        println("Adding characters...");
        crowedPlayer = getRand().nextInt(playerNum);
        players.add(new HumanPlayer(this));
        for (int i = 1; i < playerNum; i++) {
            players.add(new ComputerPlayer(this, i + 1));
        }

        println("Dealing cards...");
        for (Player player : players) {
            player.addGoldTokens(2);
            for (int i = 0; i < 4; i++) {
                player.addCard(deck.poll());
            }
        }

        println("Starting Citadels with %d players...\nYou are player 1", playerNum);

        println("Player %d is the crowned player and goes first.", crowedPlayer + 1);
        // set the starting index for the selection phase
        startingIndex = crowedPlayer;
        String input;
        do {
            input = runCmd(input("Press t to process turns\n> "), true).getInput();
        } while (!input.equals("t"));
    }

    /* Gameplay Methods */

    /**
     * Character Selection Phase (CSP) of the game.
     * Handles the process of players choosing their characters for the round.
     * Manages the face-up and face-down card removal and character distribution.
     */
    private void CSP() {
        println("================================");
        println("SELECTION PHASE");
        println("================================");
        // Only shuffle if it is not directly from loading another game
        if (!currentPhase.equals("selection")) {
            int faceUpCount = Math.max(0, 6 - playerNum);
            while (true) {
                remainingCharacterCards = new LinkedList<>(characters);
                Collections.shuffle(remainingCharacterCards, getRand());
                // Discard a card facing down
                faceDownCard = remainingCharacterCards.poll();
                println("A mystery character was removed.");
                // Discard cards facing up
                faceUpCards = new ArrayList<>();
                boolean removedKing = false;
                for (int i = 0; i < faceUpCount; i++) {
                    CharacterCard faceUpCard = remainingCharacterCards.poll();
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
            currentPhase = "selection";
        }
        // Begin to select the character one by one, starting from the crowned player
        int currentPlayer = startingIndex;
        do {
            // Handle the 7th player
            if (remainingCharacterCards.size() == 1) {
                remainingCharacterCards.add(faceDownCard);
                faceDownCard = null;
            }

            // Reset the players
            players.get(currentPlayer).setBuiltCount(0);
            players.get(currentPlayer).setAbilityUsed(false);
            players.get(currentPlayer).setAlive(true);

            // Choose a character
            final int chosenCardIndex = players.get(currentPlayer).chooseCharacterCard(remainingCharacterCards, faceUpCards);
            players.get(currentPlayer).setCharacterCard(remainingCharacterCards.get(chosenCardIndex));

            // Prepare to move to the next player
            remainingCharacterCards.remove(chosenCardIndex);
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
            startingIndex = currentPlayer = (currentPlayer + 1) % playerNum;
        } while (currentPlayer != crowedPlayer);
        // Reset the starting index to prepare for the turn phase
        startingIndex = 0;
    }

    /**
     * Turn Phase (TP) phase of the game.
     * Processes each player's turn in order of character rank.
     * Handles character abilities, resource collection, building, and special district effects.
     */
    private void TP() {
        currentPhase = "turn";
        println("Character choosing is over, action round will now begin.");
        println("================================");
        println("TURN PHASE");
        println("================================");
        ArrayList<ArrayList<String>> actions = new ArrayList<>();
        for (int i = 0; i < characterNum; i++) {
            actions.add(new ArrayList<>());
        }
        for (int i = startingIndex; i < characterNum; i++, startingIndex++) {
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
                    if (j == 0 && !abilityUsed && !resourceCollected) {
                        executable = true;
                        println("\nYour turn.");
                    }

                    // Use special ability
                    if (!abilityUsed) {
                        int targetNum;
                        targetNum = currentPlayer.useAbility(characterNames);
                        // Handle the special ability
                        if (targetNum != -1 && currentCharacter.getName().equals("Assassin")) {
                            actions.get(targetNum - 1).add("assassinated");
                        } else if (targetNum != -1 && currentCharacter.getName().equals("Thief")) {
                            actions.get(targetNum - 1).add("stolen");
                        }
                        abilityUsed = true;
                    } else if (j == 0 && (currentCharacter.getName().equals("Assassin") || currentCharacter.getName().equals("Thief"))) {
                        println("You have used your %s ability before you saved your game progress.", currentCharacter.getName());
                    }

                    // Gain resources
                    if (!resourceCollected) {
                        currentPlayer.gainResources();
                        resourceCollected = true;
                    } else if (j == 0) {
                        println("You have collected resources before you saved your game progress.");
                    }

                    // Prompt for more user inputs
                    currentPlayer.moreActions();

                    // Poor House ability
                    if (currentPlayer.getGoldTokens() == 0) {
                        for (DistrictCard card : currentPlayer.getCityCards()) {
                            if (card.getName().equals("Poor House")) {
                                currentPlayer.addGoldTokens(1);
                                println("Player %d received 1 gold token from Poor House special ability.", j + 1);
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
                                println("Player %d drew 2 cards from Poor House special ability.", j + 1);
                                break;
                            }
                        }
                    }

                    resourceCollected = abilityUsed = executable = false;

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
        // Reset the starting index to prepare for the selection phase
        startingIndex = crowedPlayer;
    }

    /**
     * Determines and announces the winner of the game.
     * Calculates final scores for all players and identifies the player with the highest score.
     */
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

    /**
     * Starts a new round of the game.
     * Resets character cards and player states, then runs the Character Selection Phase
     * followed by the Turn Phase. Continues until end condition is met.
     * Uses recursion to handle multiple rounds.
     */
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
        return deck;
    }

    public DistrictCard drawCard() {
        return deck.poll();
    }

    public void discardCard(DistrictCard card) {
        deck.add(card);
    }

    public LinkedList<CharacterCard> getCharacters() {
        return characters;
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

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public void setEndCondition(int endCondition) {
        this.endCondition = endCondition;
    }

    public int getEndCondition() {
        return endCondition;
    }

    public DistrictCard getStubDistrictCard() {
        return stubDistrictCard;
    }

    /* Methods for Testing */
    public CharacterCard getCurrentCharacter() {
        return currentCharacter;
    }
}
