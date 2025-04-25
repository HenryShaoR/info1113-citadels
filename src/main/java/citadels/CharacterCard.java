package citadels;

public class CharacterCard extends Card {
    private final String name;
    private final String ability;
    private final int rank;

    public CharacterCard(String name, String ability, int rank) {
        this.name = name;
        this.ability = ability;
        this.rank = rank;
    }

    @Override
    public String toString() {
        return name + ": " + ability;
    }

    @Override
    public String getName() {
        return name;
    }

    public int getRank() {
        return rank;
    }

    @Override
    public String getAbility() {
        return ability;
    }
}
