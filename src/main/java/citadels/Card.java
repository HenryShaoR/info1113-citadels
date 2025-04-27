package citadels;

abstract public class Card {
    protected final App app;
    protected String name;
    protected String ability;

    public Card(App app, String name, String ability ) {
        this.app = app;
        this.name = name;
        this.ability = ability;
    }

    @Override
    abstract public String toString();

    public String getName() {
        return name;
    }

    public String getAbility() {
        return ability;
    }

    /**
     * @param player - the player who is to take the action
     * @param param - the parameters to instruct how to use the ability.
     * @return if the ability is successfully used.
     */
    abstract public boolean takeAction(Player player, String param);
}
