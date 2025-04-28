package citadels;

public enum Threshold {
    LOWER_RESOURCE(4.0),
    UPPER_RESOURCE(10.0),
    BUILD(2.0),
    REDRAW(4.0),
    SWAP(0.8),
    MAGICIAN(0.5),
    BISHOP(5.0),
    ARCHITECT(10.0);

    private final double value;

    Threshold(double value) {
        this.value = value;
    }

    public double getValue() {
        return value;
    }
}
