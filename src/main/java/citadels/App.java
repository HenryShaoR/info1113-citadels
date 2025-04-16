package citadels;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import java.io.*;
import java.util.*;

import static citadels.Util.*;

public class App {

    private final Scanner scanner = new Scanner(System.in);
    private Random rand = new Random();

    private boolean debug = false;

    private byte playerNum = 0;
    private ArrayList<Player> players =  new ArrayList<>();
    private LinkedList<DistrictCard> districts =  new LinkedList<>();
    private LinkedList<CharacterCard> characters =  new LinkedList<>();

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
        // Store District Cards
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
            print("Enter how many players [4-7]:\n> ");
            String input = scanner.nextLine();
            try {
                playerNum = Byte.parseByte(input);
                // input.length() > 1 to consider overflow
                if (playerNum < 4 || playerNum > 7 || input.length() > 1) {
                    println("Player number must be between 4 and 7");
                } else {
                    break;
                }
            }  catch (NumberFormatException e) {
                println("Input is not a number");
            }
        }  while (true);

        println("Shuffling deck...");
        Collections.shuffle(districts);
        Collections.shuffle(characters);

        println("Adding characters...");
        byte crowedPlayer = (byte) rand.nextInt(playerNum);
        for (byte i = 0; i < playerNum; i++) {
            players.add(new Player(i == crowedPlayer));
        }

        println("Dealing cards...");
        for (Player player : players) {
            player.addGoldTokens(2);
            player.addCard(districts.poll());
            player.addCard(districts.poll());
            player.addCard(districts.poll());
            player.addCard(districts.poll());
        }

        print("Starting Citadels with %d players...\nYou are player 1", playerNum);

        // ========================================= Character Selection Phase =========================================

        print("Player %d is the crowned player and goes first.\n" +
                "Press t to process turns\n" +
                "================================\n" +
                "SELECTION PHASE\n" +
                "================================\n",
                crowedPlayer + 1);

        
	}

    public static void main(String[] args) {
        App app = new App();
    }

}
