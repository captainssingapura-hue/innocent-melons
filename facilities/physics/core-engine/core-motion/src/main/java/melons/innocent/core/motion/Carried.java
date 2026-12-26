package melons.innocent.core.motion;

/**
 * How whatever is on something went along when that moved and turned, as one thing with it.
 *
 * @param from   some spot of it, where it was
 * @param to     that same spot, where it is now
 * @param turned how all of it has turned meanwhile
 */
public record Carried(Spot from, Spot to, Turn turned) {

    /** Where what was at {@code spot} is now. */
    public Spot spot(final Spot spot) {
        return to.plus(turned.turned(spot.minus(from)));
    }

    /** The way that {@code way} now is. */
    public Spot way(final Spot way) {
        return turned.turned(way);
    }

    /** By how much what faced over the ground now faces otherwise, in degrees. */
    public double degrees() {
        final Spot ahead = turned.turned(new Spot(0, 0, 1));
        return Math.toDegrees(Math.atan2(ahead.across(), ahead.along()));
    }
}
