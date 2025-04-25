package citadels;

public class CharacterCard extends Card {
    private final String name;
    private final String ability;
    private final int number;

    public CharacterCard(String name, String ability, int number) {
        this.name = name;
        this.ability = ability;
        this.number = number;
    }

    @Override
    public String toString() {
        return name + ": " + ability;
    }

    @Override
    public String getName() {
        return name;
    }

    public int getNumber() {
        return number;
    }

    @Override
    public String getAbility() {
        return ability;
    }
}
