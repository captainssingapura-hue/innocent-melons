package melons.innocent.core.vehicles;

/**
 * A tyre, in metres.
 *
 * @param radius how far it reaches from its axle to the ground
 * @param width  how wide it is
 */
public record Tyre(double radius, double width) {

    public Tyre {
        if (!(radius > 0 && width > 0)) {
            throw new IllegalArgumentException("a tyre is some way round and some way wide: " + radius + ", " + width);
        }
    }
}
