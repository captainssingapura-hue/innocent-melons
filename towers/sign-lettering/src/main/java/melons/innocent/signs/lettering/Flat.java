package melons.innocent.signs.lettering;

/**
 * A point in the plane a line of lettering is laid in: so far across to the right and so far up, as a reader facing
 * the lettering has them.
 *
 * @param x how far across
 * @param y how far up
 */
public record Flat(double x, double y) {

    /** This point moved by {@code by} each way, and then scaled from there by {@code across} and {@code up}. */
    Flat moved(final double byX, final double byY, final double across, final double up) {
        return new Flat((x + byX) * across, (y + byY) * up);
    }
}
