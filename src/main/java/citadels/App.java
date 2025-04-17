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
    private final ArrayList<Player> players =  new ArrayList<>();
    private final LinkedList<DistrictCard> districts =  new LinkedList<>();
    private final LinkedList<CharacterCard> characters =  new LinkedList<>();

    private String runCmd(String input, boolean defaultHelp) {
        if (input.equals("t")) {
            return "t";
        }
        if (input.equals("hand")) {
            print("123");
        } else if (input.equals("gold")) {
            print("Your have %d gold.", players.get(0).getGoldTokens());
        } else if (input.equals("action")) {
            print("234");
        } else if (input.equals("debug")) {
            debug = !debug;
            if (debug) {
                print("Enabled debug mode. You can now see all player’s hands.");
            } else {
                print("Disabled debug mode. You cannot see any player’s hands.");
            }
        }

        else {
            if (defaultHelp) {
                print("help");
            } else {
                return input;
            }
        }
        return "";
    }

    private String runCmd(String input) {
        return runCmd(input, false);
    }

    private <T extends Card> void randInsert (LinkedList<T> cards, T newCard) {
        cards.add(rand.nextInt(cards.size() + 1), newCard);
    }

    private void CSP() {
        // ========================================= Character Selection Phase =========================================

        print("================================\n" +
                        "SELECTION PHASE\n" +
                        "================================\n",
                crowedPlayer + 1);
        while (!runCmd(input(), true).equals("t"));
        int faceUpCount = Math.max(0, 6 - playerNum);
        // Discard a card facing down
        CharacterCard faceDownCard = characters.poll();
        // Discard cards facing up
        ArrayList<CharacterCard> faceUpCards = new ArrayList<>();
        for (int i = 0; i < faceUpCount; i++) {
            println("A mystery character was removed.");
            CharacterCard faceUpCard = characters.poll();
            assert faceUpCard != null;
            println("%s was removed.", faceUpCard.getName());
            // Cannot discard king
            if (faceUpCard.getName().equals("King")) {
                println("The King cannot be visibly removed, trying again..");
                final CharacterCard king = faceUpCard;
                faceUpCard = characters.poll();
                assert faceUpCard != null;
                println("A mystery character was removed.");
                println("%s was removed.", faceUpCard.getName());
                // Put back the king and shuffle
                characters.add(king);
                Collections.shuffle(characters);
            }
            // Move the cards into the facing up pile
            faceUpCards.add(faceUpCard);

            // Begin to select the character one by one, starting from the crowned player
            int currentPlayer = crowedPlayer;
            do {
                while (!runCmd(input()).equals("t") && currentPlayer != 0) {
                    println("It is not your turn. Press t to continue with other player turns.");
                }
                currentPlayer = (currentPlayer + 1) % playerNum;
            } while (currentPlayer != crowedPlayer);
        }
    }

    private boolean newRound() {
        CSP();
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
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\t");
                characters.add(new CharacterCard(data[0], data[1]));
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
        Collections.shuffle(characters);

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
