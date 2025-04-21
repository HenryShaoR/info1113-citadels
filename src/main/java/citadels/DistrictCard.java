package citadels;

public class DistrictCard extends Card {
    private String name = "";
    private String colour = "";
    private int cost = 0;
    private String text = null;

    public DistrictCard(String name, String colour, int cost, String text) {
        this.name = name;
        this.colour = colour;
        this.cost = cost;
        this.text = text;
    }

    public DistrictCard(String name, String colour, int cost) {
        this.name = name;
        this.colour = colour;
        this.cost = cost;
    }

    public DistrictCard(String[] args) {
        this.name = args[0];
        this.colour = args[2];
        this.cost = Integer.parseInt(args[3]);
        if (args.length == 5) {
            this.text = args[4];
        }
    }

    @Override
    public String toString() {
        return String.format("%s [%s%d]", name, colour, cost);
    }

    public String getName() {
        return name;
    }

    public int getCost() {
        return cost;
    }
}
