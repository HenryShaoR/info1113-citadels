package citadels;

/**
 * Abstract base class representing a card in the Citadels game.
 * This class provides the basic structure for both District and Character cards.
 */
abstract public class Card implements GameObject {
    /** Reference to the main game application */
    protected final App app;
    /** Description of the card's special ability */
    private String ability;
    /** Name of the card */
    private String name;

    /**
     * Constructs a new Card with the specified properties.
     * @param app The main game application instance
     * @param name The name of the card
     * @param ability The description of the card's special ability
     */
    public Card(App app, String name, String ability) {
        this.app = app;
        this.name = name;
        this.ability = ability;
    }

    /* Abstract Methods */

    /**
     * Returns a string representation of the card.
     * @return A string describing the card
     */
    @Override
    abstract public String toString();

    /**
     * Executes the card's special ability.
     * @param player The player who is using the ability
     * @param param Parameters specifying how to use the ability
     * @return true if the ability was successfully used, false otherwise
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
