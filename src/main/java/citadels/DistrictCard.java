package citadels;

import java.util.HashMap;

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
        HashMap<String, Integer> colourMap = new HashMap<>();
         colourMap.put("red", 0);
         colourMap.put("yellow", 1);
         colourMap.put("green", 2);
         colourMap.put("blue", 3);
         colourMap.put("purple", 4);
         return colourMap.get(colour) > colourMap.get(other.colour);
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public void setDestroyed(boolean destroyed) {
        this.destroyed = destroyed;
    }
}
