package melons.innocent.powertrain.running;

/**
 * What a test stand puts on an engine's crank.
 *
 * @param way    how it holds it back
 * @param amount as much as {@code way} says it is
 */
public record StandLoad(Way way, double amount) {

    /** How a stand holds an engine back. */
    public enum Way {
        /** Not at all: it revs free. */
        FREE,
        /** A water brake, holding harder by the square of the revs: the amount is how hard at the engine's limit. */
        WATER,
        /** Its revs held, whatever it does, the stand turning it where it does not: the amount is how fast. */
        HELD
    }

    public StandLoad {
        if (!(amount >= 0)) {
            throw new IllegalArgumentException("a load, or none: " + amount);
        }
    }

    /** None. */
    public StandLoad() {
        this(Way.FREE, 0);
    }
}
