package citadels;


import processing.data.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;

import static citadels.Util.*;

public abstract class Player implements GameObject {
    protected final App app;
    private final ArrayList<DistrictCard> cityCards = new ArrayList<>();
    private ArrayList<DistrictCard> handCards = new ArrayList<>();
    private ArrayList<String> faceUpCharactersNames = new ArrayList<>();
    private CharacterCard characterCard;
    private int playerNum;
    private int goldTokens = 0;
    private int builtCount = 0;
    private boolean abilityUsed = false;
    private boolean firstCity = false;
    private boolean alive = true;

    public Player(App app, int playerNum) {
        this.app = app;
        this.playerNum = playerNum;
    }

    /* Abstract Methods */

    public abstract int chooseCharacterCard(LinkedList<CharacterCard> characterCards, ArrayList<CharacterCard> faceUpCards);

    public abstract void gainResources();

    public abstract void moreActions();

    /**
     * Use assassin and thief's abilities
     *
     * @param characterNames - the names of the characters that the player can use the ability on in the order of.
     * @return -1 is the player did not use the ability, otherwise return the target player number.
     */
    public abstract int useAbility(ArrayList<String> characterNames);

    /* Object Saver and Loader */

    @Override
    public JSONObject exportJSON() {
        JSONObject player = new JSONObject();

        player.setInt("playerNum", playerNum);

        player.setJSONArray("cityCards", toJSONArray(cityCards));
        player.setJSONArray("handCards", toJSONArray(handCards));
        player.setString("faceUpCharactersNames", arrayStringify(faceUpCharactersNames));

        if (characterCard != null) {
            player.setJSONObject("characterCard", characterCard.exportJSON());
        }

        player.setInt("playerNum", playerNum);
        player.setInt("goldTokens", goldTokens);
        player.setInt("builtCount", builtCount);
        player.setBoolean("abilityUsed", abilityUsed);
        player.setBoolean("firstCity", firstCity);
        player.setBoolean("alive", alive);

        return player;
    }

    @Override
    public void loadJSON(JSONObject obj) {
        loadJSONArray(obj.getJSONArray("cityCards"), cityCards, app.getStubDistrictCard());
        loadJSONArray(obj.getJSONArray("handCards"), handCards, app.getStubDistrictCard());
        faceUpCharactersNames = arrayParse(obj.getString("faceUpCharactersNames"));

        JSONObject character = obj.getJSONObject("characterCard");
        if (character != null) {
            characterCard = app.getCharacters().get(character.getInt("rank") - 1);
        } else {
            characterCard = null;
        }

        playerNum = obj.getInt("playerNum");
        goldTokens = obj.getInt("goldTokens");
        builtCount = obj.getInt("builtCount");
        abilityUsed = obj.getBoolean("abilityUsed");
        firstCity = obj.getBoolean("firstCity");
        alive = obj.getBoolean("alive");
    }

    /* Core Methods */

    public boolean build(String targetNum) {
        if (getBuiltCount() >= 3 || (getBuiltCount() >= 1 && !getCharacterCard().getName().equals("Architect"))) {
            println("You cannot build any more buildings in this turn.");
            return false;
        }

        int targetIndex;
        try {
            targetIndex = Integer.parseInt(targetNum) - 1;
            if (targetIndex < 0 || targetIndex >= getHandCards().size()) {
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        boolean hasFactory = false;

        for (DistrictCard cityCard : getCityCards()) {
            if (cityCard.getName().equals("Factory")) {
                hasFactory = true;
                break;
            }
        }
        DistrictCard card = getHandCards().get(targetIndex);
        if (card.getCost() - ((hasFactory) ? 1 : 0) > getGoldTokens()) {
            println("You cannot afford to build this building.");
            return false;
        }

        // Quarry special ability
        boolean hasQuarry = false;
        for (DistrictCard cityCard : getCityCards()) {
            if (cityCard.getName().equals("Quarry")) {
                hasQuarry = true;
                break;
            }
        }

        boolean alreadyBuilt = false;
        for (DistrictCard cityCard : getCityCards()) {
            if (cityCard.getName().equals(card.getName())) {
                if (hasQuarry) {
                    alreadyBuilt = true;
                    break;
                }
                println("You cannot build duplicated districts.");
                return false;
            }
        }

        if (alreadyBuilt) {
            ArrayList<String> builtDistrictsNames = new ArrayList<>();
            boolean duplicationExists = false;
            for (DistrictCard cityCard : getCityCards()) {
                if (builtDistrictsNames.contains(cityCard.getName())) {
                    duplicationExists = true;
                    break;
                }
                builtDistrictsNames.add(cityCard.getName());
            }

            if (duplicationExists) {
                println("You cannot use Quarry's special ability when there are duplicated districts already in the city.");
                return false;
            }
        }

        getHandCards().remove(card);
        getCityCards().add(card);
        println("Built %s", card.toString());
        setBuiltCount(getBuiltCount() + 1);
        addGoldTokens(-card.getCost() + ((hasFactory) ? 1 : 0));

        verifyFirstCity();
        return true;
    }

    public int calculateScore() {
        final String divider = "+--------------------------------------+------------------+";
        println("\n\nScore calculation breakdown for Player %d", playerNum);
        println(divider);
        printRow("Item", "Scores Rewarded");
        println(divider);
        int score = 0;
        boolean hasHauntedCity = false, hasAnotherPurple = false;
        Set<String> types = new HashSet<>();
        for (DistrictCard card : cityCards) {
            // Score points equal to the building cost of each district.
            score += card.getCost();
            printRow(card.getName(), card.getCost());
            if (card.getColour().equals("purple")) {
                if (card.getName().equals("Haunted City")) {
                    hasHauntedCity = true;
                } else {
                    hasAnotherPurple = true;
                }
            }
        }
        println(divider);
        printRow("Total costs to build the city", score);
        // Museum ability
        for (DistrictCard card : cityCards) {
            if (card.getCardCountUnderMuseum() > 0) {
                printRow("Ability of " + card.getName(), card.getCardCountUnderMuseum());
                score += card.getCardCountUnderMuseum();
            }
        }

        for (DistrictCard card : cityCards) {
            // Score any extra points from your unique districts.
            switch (card.getName()) {
                case "Dragon Gate":
                case "University":
                    printRow("Ability of " + card.getName(), 2);
                    score += 2;
                    break;
                case "Imperial Treasury":
                    printRow("Ability of " + card.getName(), getGoldTokens());
                    score += getGoldTokens();
                    break;
                case "Map Room":
                    printRow("Ability of " + card.getName(), getHandCards().size());
                    score += getHandCards().size();
                    break;
                case "Wishing Well":
                    int delta = 0;
                    for (DistrictCard card2 : cityCards) {
                        if (card2.getColour().equals("purple")) {
                            delta++;
                        }
                    }
                    delta--;
                    printRow("Ability of " + card.getName(), delta);
                    score += delta;
                    break;
            }
            types.add(card.getColour());
        }
        // If your cityCards has at least one district of each type, score 3 points.
        if (types.size() == 5) {
            printRow("Building a District of Each Type", 3);
            score += 3;
        } else if (types.size() == 4 && hasHauntedCity && hasAnotherPurple) {
            // For victory points, the Haunted City is considered to be of the colour of your choice.

            ArrayList<String> allColours = new ArrayList<>();
            allColours.add("red");
            allColours.add("yellow");
            allColours.add("green");
            allColours.add("blue");
            allColours.add("purple");

            String missingColour = "Another Colour";
            for (String colour : allColours) {
                if (!types.contains(colour)) {
                    missingColour = colour;
                    break;
                }
            }
            printRow(String.format("Haunted City is Considered %s", missingColour), 0);
            printRow("Building a District of Each Type", 3);
            score += 3;
        }
        // The player who first completed their city scores 4 points.
        if (firstCity) {
            printRow("The First to Complete a City", 4);
            score += 4;
        } else {
            // Any other player who completed their city scores 2 points
            if (cityCards.size() >= app.getEndCondition()) {
                printRow("Completing a City", 2);
                score += 2;
            }
        }
        println(divider);
        printRow("Total Score", score);
        println(divider);
        return score;
    }

    public void destroyCard(DistrictCard card, boolean byWarlord) {
        if (card.getName().equals("Bell Tower") && card.isAbilityUsed()) {
            println("Bell Tower is destroyed. Reverting the game end condition to 8 districts in a city");
            app.setEndCondition(8);
        }
        card.setAbilityUsed(false);
        if (byWarlord) {
            app.addDestroyed(card);
        } else {
            app.discardCard(card);
        }
        cityCards.remove(card);
    }

    public int gainExtraCoinsFromCard(String colour) {
        int coinsToGain = 0;
        for (DistrictCard card : getCityCards()) {
            if (card.getColour().equals(colour) || card.getName().equals("School Of Magic")) {
                coinsToGain++;
            }
        }
        return coinsToGain;
    }

    public boolean notDuplicated(DistrictCard targetCard) {
        for (DistrictCard card : cityCards) {
            if (card.getName().equals(targetCard.getName())) {
                return false;
            }
        }
        return true;
    }

    public void printRow(Object leftCol, Object rightCol) {
        println("| " + String.format("%" + 36 + "s", leftCol) + " | " + String.format("%-" + 16 + "s", rightCol) + " |");
    }

    public void redraw(DistrictCard card) {
        handCards.remove(card);
        handCards.add(app.drawCard());
        app.discardCard(card);
    }

    public void swapHandCards(Player other) {
        ArrayList<DistrictCard> temp = handCards;
        handCards = other.handCards;
        other.handCards = temp;
    }

    public void verifyFirstCity() {
        if (getCityCards().size() >= app.getEndCondition()) {
            boolean isFirstCity = true;
            for (Player player : app.getPlayers()) {
                if (player.getCityCards().size() >= app.getEndCondition() && player.getPlayerNum() != playerNum) {
                    isFirstCity = false;
                    break;
                }
            }
            setFirstCity(isFirstCity);
        }
    }

    /* Getters, Setters, and Helpers */

    // abilityUsed

    public boolean isAbilityUsed() {
        return abilityUsed;
    }

    public void setAbilityUsed(boolean abilityUsed) {
        this.abilityUsed = abilityUsed;
    }

    // alive

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    // builtCount

    public int getBuiltCount() {
        return builtCount;
    }

    public void setBuiltCount(int builtCount) {
        this.builtCount = builtCount;
    }

    // characterCard

    public CharacterCard getCharacterCard() {
        return characterCard;
    }

    public void setCharacterCard(CharacterCard characterCard) {
        this.characterCard = characterCard;
    }

    // cityCards

    public ArrayList<DistrictCard> getCityCards() {
        return cityCards;
    }

    // faceUpCharactersNames

    public ArrayList<String> getFaceUpCharactersNames() {
        return faceUpCharactersNames;
    }

    public void setFaceUpCharactersNames(ArrayList<String> faceUpCharactersNames) {
        this.faceUpCharactersNames = faceUpCharactersNames;
    }

    // firstCity

    public void setFirstCity(boolean firstCity) {
        this.firstCity = firstCity;
    }

    // goldTokens
    public void addGoldTokens(int goldTokens) {
        this.goldTokens += goldTokens;
    }

    public int getGoldTokens() {
        return goldTokens;
    }

    public void setGoldTokens(int goldTokens) {
        this.goldTokens = goldTokens;
    }

    // handCards
    public void addCard(DistrictCard card) {
        handCards.add(card);
    }

    public ArrayList<DistrictCard> getHandCards() {
        return handCards;
    }

    // playerNum
    public int getPlayerNum() {
        return playerNum;
    }
}
