package melons.innocent.grounds.real;

import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;

/**
 * How tall a place's trees are where no map says: as tall as a grown wood is anywhere well below the line over which
 * no trees grow, and less and less over the last of the way up to it, where they are no more than bent and low. What
 * is over the line, a wood the land-cover map has there all the same, is as low as at it. The figures are chosen.
 *
 * @param line how high over the sea trees end, in metres
 * @param land how high over the sea the land is so many metres east and north of the place's middle, in metres
 */
record RuledTallness(double line, DoubleBinaryOperator land) implements Tallness {

    /** How tall a grown wood is, and how tall trees are where they end, in metres. */
    static final double GROWN = 16;
    static final double LAST = 4;
    /** How far under where they end trees begin to be less tall, in metres. */
    static final double LESSENS = 800;

    @Override
    public OptionalDouble metres(final double east, final double north) {
        final double under = Math.clamp((line - land.applyAsDouble(east, north)) / LESSENS, 0, 1);
        return OptionalDouble.of(LAST + (GROWN - LAST) * under);
    }

    @Override
    public boolean measured() {
        return false;
    }
}
