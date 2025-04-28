package citadels;

abstract public class Card implements GameObject {
    protected final App app;
    private String ability;
    private String name;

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

    /* Getters and Setters*/

    public String getAbility() {
        return ability;
    }

    public void setAbility(String ability) {
        this.ability = ability;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
