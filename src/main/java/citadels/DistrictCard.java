package citadels;

import java.util.Random;

public class DistrictCard extends Card {
    private final String name;
    private final String colour;
    private final int cost;
    private final String ability;
    private boolean destroyed;

    public DistrictCard(String[] args) {
        this.name = args[0];
        this.colour = args[2];
        this.cost = Integer.parseInt(args[3]);
        this.ability = (args.length == 5) ? args[4] : "(This district has no special ability.)";
    }

    @Override
    public String toString() {
        return String.format("%s [%s%d]", name, colour, cost);
    }

    @Override
    public String getName() {
        return name;
    }

    public String getColour() {
        return colour;
    }

    public int getCost() {
        return cost;
    }

    @Override
    public String getAbility() {
        return ability;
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

    public boolean isDestroyed() {
        return destroyed;
    }

    public void setDestroyed(boolean destroyed) {
        this.destroyed = destroyed;
    }
}
