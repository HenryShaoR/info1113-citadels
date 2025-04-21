package citadels;

public class CharacterCard extends Card {
    private String name;
    private String ability;
    private int number = 0;
    private boolean abilityUsed = false;

    public CharacterCard(String name, String ability, int number) {
        this.name = name;
        this.ability = ability;
        this.number = number;
    }

    @Override
    public String toString(){
        return name + ": " + ability;
    }

    @Override
    public String getName() {
        return name;
    }

    public int getNumber() {
        return number;
    }

    public boolean isAbilityUsed() {
        return abilityUsed;
    }

    public void setAbilityUsed(boolean abilityUsed) {
        this.abilityUsed = abilityUsed;
    }

    @Override
    public String getAbility() {
        return ability;
    }
}
