package melons.innocent.core.index;

import melons.innocent.core.motion.Spot;

/**
 * A box upright in the world: the least and the most a thing reaches across, up and along, in centimetres. Two
 * boxes that only touch are taken to overlap, so nothing near is ever left out.
 *
 * @param least the least it reaches each way
 * @param most  the most it reaches each way
 */
public record Bounds(Spot least, Spot most) {

    public Bounds {
        if (least.across() > most.across() || least.up() > most.up() || least.along() > most.along()) {
            throw new IllegalArgumentException("a box no less than nothing every way: " + least + " to " + most);
        }
    }

    /** The box round {@code middle}, reaching {@code reach} every way from it. */
    public Bounds(final Spot middle, final double reach) {
        this(middle.minus(new Spot(reach, reach, reach)), middle.plus(new Spot(reach, reach, reach)));
    }

    /** Whether it and {@code other} overlap, or touch. */
    public boolean overlaps(final Bounds other) {
        return least.across() <= other.most.across() && other.least.across() <= most.across()
                && least.up() <= other.most.up() && other.least.up() <= most.up()
                && least.along() <= other.most.along() && other.least.along() <= most.along();
    }

    /** Whether {@code spot} is in it, or on its side. */
    public boolean holds(final Spot spot) {
        return least.across() <= spot.across() && spot.across() <= most.across() && least.up() <= spot.up()
                && spot.up() <= most.up() && least.along() <= spot.along() && spot.along() <= most.along();
    }

    /** The most it reaches any one way: its size, for the level it is entered at. */
    public double size() {
        final Spot span = most.minus(least);
        return Math.max(span.across(), Math.max(span.up(), span.along()));
    }

    /** The box round both it and {@code other}. */
    public Bounds and(final Bounds other) {
        return new Bounds(new Spot(Math.min(least.across(), other.least.across()),
                Math.min(least.up(), other.least.up()), Math.min(least.along(), other.least.along())),
                new Spot(Math.max(most.across(), other.most.across()), Math.max(most.up(), other.most.up()),
                        Math.max(most.along(), other.most.along())));
    }

    /** The box {@code share} of the way from it to {@code other}, each corner moved alike. */
    public Bounds toward(final Bounds other, final double share) {
        return new Bounds(least.plus(other.least.minus(least).times(share)),
                most.plus(other.most.minus(most).times(share)));
    }

    /** Its middle. */
    public Spot middle() {
        return least.plus(most).times(0.5);
    }
}
