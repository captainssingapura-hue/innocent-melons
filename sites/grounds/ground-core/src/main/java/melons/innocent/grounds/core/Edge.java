package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** A surface along a straight line between two of its points beside each other, with whatever is dug across it. */
record Edge(Surface top) {

    /** How near two spots of the line may be, of its whole length, and still be one. */
    private static final double TOUCH = 1e-9;

    /** The spots it goes straight between, from {@code one} to {@code other}. */
    List<Spot> from(final Spot one, final Spot other) {
        final Spot way = other.minus(one);
        // all it may be made of: the ground, and every piece of what is dug by the line
        final List<double[]> lines = new ArrayList<>();
        lines.add(new double[] {one.up(), way.up()});
        final TreeSet<Double> turns = new TreeSet<>(List.of(0.0, 1.0));
        final Bounds round = new Bounds(one, one).and(new Bounds(other, other));
        for (final Dug pit : top.pits()) {
            for (final Flat flat : pit.over(round) ? pit.flats() : List.<Flat>of()) {
                final Plane face = flat.plane();
                final double at = face.high(one.across(), one.along());
                lines.add(new double[] {at, face.high(other.across(), other.along()) - at});
                for (int corner = 0; corner < flat.corners().size(); corner++) {
                    final double from = flat.within(corner, one.across(), one.along());
                    turns.add(from / (from - flat.within(corner, other.across(), other.along())));
                }
            }
        }
        for (int first = 0; first < lines.size(); first++) {
            for (int second = 0; second < first; second++) {
                turns.add((lines.get(second)[0] - lines.get(first)[0]) / (lines.get(first)[1] - lines.get(second)[1]));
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
