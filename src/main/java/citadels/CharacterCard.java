package citadels;

public class CharacterCard extends Card {
    private String name;
    private String ability;

    public CharacterCard(String name, String ability) {
        this.name = name;
        this.ability = ability;
    }

    @Override
    public String toString(){
        return name + ": " + ability;
    }

    public String getName() {
        return name;
    }

    public void useAbility(Player target){

    }
}
