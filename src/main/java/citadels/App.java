package citadels;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import java.io.*;
import java.util.*;

import static citadels.Util.*;

public class App {
    private final Random rand = new Random();

    private boolean debug = false;

    private int playerNum;
    private int crowedPlayer;
    private final ArrayList<Player> players = new ArrayList<>();
    private final LinkedList<DistrictCard> districts =  new LinkedList<>();
    private final LinkedList<CharacterCard> characters =  new LinkedList<>();

    private String runCmd(String input, boolean defaultHelp) {
        switch (input.toLowerCase()) {
            case "t":
                break;
            case "hand":
                print("123");
                break;
            case "gold":
                print("Your have %d gold.", players.get(0).getGoldTokens());
                break;
            case "action":
                print("234");
                break;
            case "debug":
                debug = !debug;
                if (debug) {
                    print("Enabled debug mode. You can now see all player’s hands.");
                } else {
                    print("[WARN: Unspecified Output] Disabled debug mode. You cannot see any player’s hands.");
                }
                break;
            case "help":
                println("Available commands:");
                println("info : show information about a character or building");
                println("t : processes turns");
                println("all : shows all current game info");
                println("citadel/list/city : shows districts built by a player");
                println("hand : shows cards in hand");
                println("gold [p] : shows gold of a player");
                println("build <place in hand> : Builds a building into your city");
                println("action : Gives info about your special action and how to");
                println("perform it");
                println("end : Ends your turn");
                break;
            default:
                if (defaultHelp) {
                    println("Available commands:");
                    println("info : show information about a character or building");
                    println("t : processes turns");
                    println("all : shows all current game info");
                    println("citadel/list/city : shows districts built by a player");
                    println("hand : shows cards in hand");
                    println("gold [p] : shows gold of a player");
                    println("build <place in hand> : Builds a building into your city");
                    println("action : Gives info about your special action and how to");
                    println("perform it");
                    println("end : Ends your turn");
                }
                break;
        }
        return input;
    }

    private String runCmd(String input) {
        return runCmd(input, false);
    }

    private <T extends Card> void randInsert (LinkedList<T> cards, T newCard) {
        cards.add(rand.nextInt(cards.size() + 1), newCard);
    }

    /**
     * Character Selection Phase
     */
    private void CSP() {
        print("================================\n" +
                        "SELECTION PHASE\n" +
                        "================================\n",
                crowedPlayer + 1);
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
            final int chosenCardIndex = players.get(currentPlayer).chooseCharacterCard(remainingCards);
            remainingCards.remove(chosenCardIndex);
            println("Player %d chose a character.", currentPlayer + 1);
            // Move to the next player
            currentPlayer = (currentPlayer + 1) % playerNum;
            while (!runCmd(input()).equals("t") && currentPlayer != crowedPlayer) {
                if (currentPlayer != 0) {
                    println("It is not your turn. Press t to continue with other player turns.");
                }
            }
        } while (currentPlayer != crowedPlayer);
    }

    /**
     * Turn Phase
     */
    private void TP() {
        println("Character choosing is over, action round will now begin.\n" +
                "================================\n" +
                "TURN PHASE\n" +
                "================================");
        for (int i = 0; i < 8; i++) {
            println("%d: %s", i + 1, characters.get(i).getName());
            boolean playerFound = false;
            for (int j = 0; j < playerNum; j++) {
                if (players.get(j).getCharacterCard().getNumber() == i + 1) {
                    println("Player %d is the %s", j + 1, characters.get(i).getName());
                    // If it is the human player
                    if (j == 0) {
                        println("Your turn.");
                    }
                    players.get(j).useDistrictAbility();
                    players.get(j).useAbility();
                    players.get(j).gainResources();

                    // The King becomes the crowned player
                    if (characters.get(i).getName().equals("King")) {
                        crowedPlayer = j;
                    }

                    playerFound = true;
                    break;
                }
            }
            if (!playerFound) {
                println("No one is the %s.", characters.get(i).getName());
            }
        }

    }

    private boolean newRound() {
        CSP();
        TP();
        return true;
    }

	public App() {
        // ============================================== Initialisation ==============================================
        File cardsFile, charactersFile;
        try {
            cardsFile = new File(URLDecoder.decode(Objects.requireNonNull(this.getClass().getResource("cards.tsv")).getPath(), StandardCharsets.UTF_8.name()));
            charactersFile = new File(URLDecoder.decode(Objects.requireNonNull(this.getClass().getResource("characters.tsv")).getPath(), StandardCharsets.UTF_8.name()));
        } catch (UnsupportedEncodingException e) {
            println("Error encoding tsv");
            throw new RuntimeException(e);
        }

        // Store District Cards
        try (BufferedReader reader = new BufferedReader(new FileReader(cardsFile))) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\t");
                int quantity = Integer.parseInt(data[1]);
                for (int i = 0; i < quantity; i++) {
                    districts.add(new DistrictCard(data));
                }
            }
        } catch (IOException e) {
            println("Error reading cards.tsv");
            throw new RuntimeException(e);
        }
        // Store Character Cards
        try (BufferedReader reader = new BufferedReader(new FileReader(charactersFile))) {
            String line;
            int i = 0;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\t");
                characters.add(new CharacterCard(data[0], data[1], ++i));
            }
        } catch (IOException e) {
            println("Error reading cards.tsv");
            throw new RuntimeException(e);
        }
        // =========================================== End of Initialisation ===========================================

        // =============================================== Initial Setup ===============================================
        do {
            String input = runCmd(input("Enter how many players [4-7]:\n> "));
            try {
                playerNum = Integer.parseInt(input);
                if (playerNum < 4 || playerNum > 7 || input.length() > 1) {
                    println("Please enter a number between 4 and 7");
                } else {
                    break;
                }
            }  catch (NumberFormatException e) {
                println("Please enter a number between 4 and 7");
            }
        } while (true);

        println("Shuffling deck...");
        Collections.shuffle(districts);

        println("Adding characters...");
        crowedPlayer = rand.nextInt(playerNum);
        players.add(new HumanPlayer(crowedPlayer == 0));
        for (int i = 1; i < playerNum; i++) {
            players.add(new ComputerPlayer(i == crowedPlayer));
        }

        println("Dealing cards...");
        for (Player player : players) {
            player.addGoldTokens(2);
            for (int i = 0; i < 4; i++) {
                player.addCard(districts.poll());
            }
        }

        print("Starting Citadels with %d players...\nYou are player 1\n", playerNum);

        print("Player %d is the crowned player and goes first.\n" +
                "Press t to process turns\n", crowedPlayer + 1);
        while (!runCmd(input(), true).equals("t"));
        while (true) {
            boolean ended = newRound();
            if (ended) {
                break;
            }
            print("Everyone is done, new round!");
        }
	}

    public static void main(String[] args) {
        App app = new App();
    }
}
