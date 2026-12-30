package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * A surface along a straight line between two of its points beside each other, with whatever is dug across it.
 *
 * @param top    the surface
 * @param pieces the flat pieces of a cell that the line is a side of; none, where nothing is dug there
 */
record Edge(Surface top, List<Cell.Part> pieces) {

    /** How near two spots of the line may be, of its whole length, and still be one. */
    private static final double TOUCH = 1e-9;
    /** How near the line a corner is to be on it, in centimetres. */
    private static final double ON = 1e-3;

    /**
     * The spots it goes straight between, from {@code one} to {@code other}: where the pieces have corners on it, and
     * nowhere else, so what hangs from it meets them corner to corner.
     */
    List<Spot> from(final Spot one, final Spot other) {
        final Spot way = other.minus(one);
        final double length = Math.hypot(way.across(), way.along());
        final TreeSet<Double> turns = new TreeSet<>(List.of(0.0, 1.0));
        for (final Cell.Part piece : pieces) {
            for (final Spot corner : piece.corners()) {
                final double x = corner.across() - one.across();
                final double z = corner.along() - one.along();
                if (Math.abs(x * way.along() - z * way.across()) < ON * length) {
                    turns.add((x * way.across() + z * way.along()) / (length * length));
                }
            }
        }
        final List<Spot> spots = new ArrayList<>();
        double last = Double.NEGATIVE_INFINITY;
        for (final double turn : turns) {
            if (turn >= 0 && turn <= 1 && turn - last > TOUCH) {
                final Spot at = one.plus(way.times(turn));
                spots.add(new Spot(at.across(), Math.min(at.up(), top.high(at.across(), at.along())), at.along()));
                last = turn;
            }
        }
        return spots;
    }
}
