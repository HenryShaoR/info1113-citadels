package citadels;

public class CharacterCard extends Card {
    private String name;
    private String ability;
    private int number = 0;

    public CharacterCard(String name, String ability, int number) {
        this.name = name;
        this.ability = ability;
        this.number = number;
    }

    @Override
    public String toString(){
        return name + ": " + ability;
    }

    public String getName() {
        return name;
    }

    public int getNumber() {
        return number;
    }

    public void useAbility(Player target){

    }
}
