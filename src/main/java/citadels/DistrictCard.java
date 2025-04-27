package citadels;

import java.util.Random;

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
        return false;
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
