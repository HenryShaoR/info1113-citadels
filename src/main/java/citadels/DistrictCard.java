package citadels;

public class DistrictCard extends Card {
    private final String name;
    private final String colour;
    private final int cost;
    private final String ability;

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
}
