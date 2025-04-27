package citadels;

import java.util.Random;

import static citadels.Util.println;

public class DistrictCard extends Card {
    private final String colour;
    private final int cost;

    public DistrictCard(App app, String[] args) {
        super(app, args[0], (args.length == 5) ? args[4] : "(This district has no special ability.)");
        this.colour = args[2];
        this.cost = Integer.parseInt(args[3]);
    }

    /* Abstract Methods Implementations */

    @Override
    public String toString() {
        return String.format("%s [%s%d]", getName(), colour, cost);
    }

    @Override
    public boolean useAbility(Player player, String param) {
        boolean executed = false;

        switch (getName()) {
            case "Haunted City":
            case "Dragon Gate":
            case "University":
            case "Imperial Treasury":
            case "Map Room":
            case "Wishing Well":
                println("The special ability will automatically apply at the end of the game");
                break;
            case "Laboratory":
                break;
            case "Smithy":
                break;
            case "Observatory":
                break;
            case "Graveyard":
                break;
            case "Library":
                break;
            case "Great Wall":
                println("The special ability will automatically apply when the Warlord tries to destroy your city.");
                break;
            case "Lighthouse":
                break;
            case "Armory":
                break;
            case "Museum":
                break;
            case "Quarry":
                break;
            case "Poor House":
                println("The special ability will automatically apply when you have no gold at the end of your turn.");
                break;
            case "Bell Tower":
                break;
            case "Factory":
                println("The special ability will automatically apply when you build another purple district.");
                break;
            case "Park":
                println("The special ability will automatically apply when you have no cards at the end of your turn.");
                break;
            case "Hospital":
                println("The special ability will automatically apply when you are assassinated.");
                break;
            case "Throne Room":
                println("The special ability will automatically apply when the Crown switches players.");
                break;
            default:
                println("The %s Card %s does not have any special ability.", getColour(), getName());
                return false;
        }
        return executed;
    }

    /* Getters and Helpers */

    public String getColour() {
        return colour;
    }

    public int getCost() {
        return cost;
    }

    public boolean betterColourThan(DistrictCard other) {
        if (colour.equals("purple")) {
            if (other.colour.equals("purple")) {
                return new Random().nextBoolean();
            } else {
                return true;
            }
        }
        if (other.colour.equals("purple")) {
            return false;
        } else {
            return new Random().nextBoolean();
        }
    }
}
