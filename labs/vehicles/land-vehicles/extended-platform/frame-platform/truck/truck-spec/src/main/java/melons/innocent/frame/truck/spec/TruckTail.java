package melons.innocent.frame.truck.spec;

/**
 * What a truck's frame is behind its last axle, and what for.
 *
 * @param behind how far behind that axle its rails end, in centimetres
 * @param draws  whether it draws a trailer, by a coupling over its driven axles; if not, it carries its load itself
 */
public record TruckTail(double behind, boolean draws) {

    /** The least that leaves room for the last axle's air springs. */
    static final double LEAST = 77.85;

    public TruckTail {
        if (!(behind >= LEAST)) {
            throw new IllegalArgumentException("a truck's rails end " + LEAST + " behind its last axle at least: "
                    + behind);
        }
    }

    /** A tractor's, no longer than it must be. */
    public TruckTail() {
        this(LEAST, true);
    }
}
