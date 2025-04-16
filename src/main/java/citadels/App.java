package citadels;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import java.io.*;
import java.util.*;

import static citadels.Util.*;

public class App {

    private Scanner scanner = new Scanner(System.in);
    private Random rand = new Random();
	private File cardsFile;
    private byte playerNum = 0;
    private ArrayList<Player> players =  new ArrayList<>();
    private LinkedList<DistrictCard> cards =  new LinkedList<>();

	public App() {
		try {
            cardsFile = new File(URLDecoder.decode(Objects.requireNonNull(this.getClass().getResource("cards.tsv")).getPath(), StandardCharsets.UTF_8.name()));
        } catch (UnsupportedEncodingException e) {
            println("Error encoding cards.tsv");
            throw new RuntimeException(e);
        }

        ArrayList<DistrictCard> sortedCards = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(cardsFile))) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\t");
                int quantity = Integer.parseInt(data[1]);
                for (int i = 0; i < quantity; i++) {
                    sortedCards.add(new DistrictCard(data));
                }
            }
        } catch (IOException e) {
            println("Error reading cards.tsv");
            throw new RuntimeException(e);
        }

        // Initial Setup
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
        while (!sortedCards.isEmpty()) {
            cards.add(sortedCards.remove(rand.nextInt(sortedCards.size())));
        }
        int crowedPlayer = rand.nextInt(playerNum);

        println("Adding characters...");
        for (byte i = 0; i < playerNum; i++) {
            players.add(new Player(i == crowedPlayer));
        }

        println("Dealing cards...");
        for (Player player : players) {
            player.addGoldTokens(2);
            player.addCard(cards.poll());
            player.addCard(cards.poll());
            player.addCard(cards.poll());
            player.addCard(cards.poll());
        }
        print("Starting Citadels with %d players...\nYou are player 1", playerNum);

	}

    public static void main(String[] args) {
        App app = new App();
    }

}
