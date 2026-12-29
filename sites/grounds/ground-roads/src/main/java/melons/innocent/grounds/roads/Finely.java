package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Strip;
import melons.innocent.road.sections.Lengthwise;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * The top of a part of a section told finely enough: no further apart than is usual, and where the road bends or leans
 * over more as it goes, as near each other as it takes for what is straight between two places to be on the road.
 *
 * @param works the section
 * @param from  how far along it the part begins, in centimetres
 * @param to    and where it ends
 */
record Finely(Lengthwise works, double from, double to) {

    private static final double METRE = 100;
    /** How far two places are from each other at most, in centimetres. */
    static final double APART = 400;
    /** Into how many at most a length that is so long is parted, halved over and over. */
    private static final int PARTED = 8;
    /** How far what is straight between two places may be off the road, in centimetres. */
    private static final double OFF = 1;
    /** How much longer a step is taken to be than it is, so that none is added for how a number is rounded. */
    private static final double HAIR = 1 + 1e-9;

    /** As much of a section as is reached. */
    Finely(final Lengthwise works, final Reach reached) {
        this(works, reached.from() * METRE, Math.min(works.length(), reached.to() * METRE));
    }

    Breadth top() {
        final int lengths = (int) Math.max(1, Math.ceil((to - from) / APART));
        final double step = (to - from) / (lengths * PARTED);
        final List<List<Spot>> lines = works.lines(step * HAIR, from, to).stream().map(side -> side.stream().map(at ->
                new Spot(at.x(), at.up(), at.z())).toList()).toList();
        final List<Integer> told = new ArrayList<>(List.of(0));
        for (int k = 0; k < lengths; k++) {
            parted(lines, k * PARTED, (k + 1) * PARTED, told);
        }
        final List<List<Spot>> places = lines.stream().map(line -> told.stream().map(line::get).toList()).toList();
        return new Breadth(IntStream.range(1, places.size()).mapToObj(k -> new Strip(places.get(k - 1), places.get(k)))
                .toList(), told.stream().map(k -> from + k * step).toList());
    }

    /** The places from {@code one}, told already, to {@code other}. */
    private void parted(final List<List<Spot>> lines, final int one, final int other, final List<Integer> told) {
        if (other - one > 1 && !straight(lines, one, other)) {
            final int middle = (one + other) / 2;
            parted(lines, one, middle, told);
            parted(lines, middle, other, told);
        } else {
            told.add(other);
        }
    }

    /** Whether the road is where two flat pieces from the one place to the other are, along its lines and between. */
    private boolean straight(final List<List<Spot>> lines, final int one, final int other) {
        final int middle = (one + other) / 2;
        for (int k = 0; k < lines.size(); k++) {
            final List<Spot> line = lines.get(k);
            if (off(line.get(middle), line.get(one), line.get(other)) > OFF) {
                return false;
            }
            if (k > 0) {
                // where the two pieces meet, from the one's left to the other's right
                final List<Spot> before = lines.get(k - 1);
                final Spot between = before.get(middle).plus(line.get(middle)).times(0.5);
                if (Math.abs(between.up() - (before.get(one).up() + line.get(other).up()) / 2) > OFF) {
                    return false;
                }
            }
        }
        return true;
    }

    private double off(final Spot middle, final Spot one, final Spot other) {
        return one.plus(other).times(0.5).minus(middle).length();
    }
}
