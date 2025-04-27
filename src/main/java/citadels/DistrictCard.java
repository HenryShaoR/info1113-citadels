package citadels;

import java.util.Random;

public class DistrictCard extends Card {
    private final String colour;
    private final int cost;

    public DistrictCard(App app, String[] args) {
        super(app, args[0], (args.length == 5) ? args[4] : "(This district has no special ability.)");
        this.name = args[0];
        this.colour = args[2];
        this.cost = Integer.parseInt(args[3]);
    }

    @Override
    public String toString() {
        return String.format("%s [%s%d]", name, colour, cost);
    }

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

    @Override
    public boolean takeAction(Player player, String param) {
        return false;
    }
}
