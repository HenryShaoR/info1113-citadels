package citadels;

/**
 * Enumeration of threshold values used for computer player's decision-making.
 * These thresholds help determine when certain actions should be taken in the game.
 */
public enum Threshold {
    /** Threshold for considering resources as low */
    LOWER_RESOURCE(4.0),
    /** Threshold for considering resources as high */
    UPPER_RESOURCE(10.0),
    /** Threshold for deciding to build */
    BUILD(2.0),
    /** Threshold for deciding to redraw cards */
    REDRAW(4.0),
    /** Threshold for deciding to swap cards */
    SWAP(0.8),
    /** Threshold for choosing the Magician character when hand contains many low-value cards */
    MAGICIAN(0.5),
    /** Threshold for choosing the Bishop character when the city is almost built */
    BISHOP(5.0),
    /** Threshold for choosing the Architect character when player has sufficient gold */
    ARCHITECT(10.0);

    private final double value;

    /**
     * Constructs a new Threshold with the specified value.
     * @param value The numerical threshold value
     */
    Threshold(double value) {
        this.value = value;
    }

    public double getValue() {
        return value;
    }
}
