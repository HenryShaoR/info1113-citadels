package citadels;

abstract public class Card {
    protected final App app;
    private final String name;
    private final String ability;

    public Card(App app, String name, String ability) {
        this.app = app;
        this.name = name;
        this.ability = ability;
    }

    /* Abstract Methods */
    @Override
    abstract public String toString();

    /**
     * @param player - the player who is to take the action
     * @param param  - the parameters to instruct how to use the ability.
     * @return if the ability is successfully used.
     */
    abstract public boolean useAbility(Player player, String param);

    /* Getters */
    public String getName() {
        return name;
    }

    public String getAbility() {
        return ability;
    }
}
