package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Strip;
import melons.innocent.road.sections.Lengthwise;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * The top of a part of a section told as finely as is asked: at places no further apart than that says, and where the
 * road bends or leans over more as it goes, as near each other as it takes for what is straight between two of them to
 * be no further off the road than that lets it.
 *
 * @param works the section
 * @param from  how far along it the part begins, in centimetres
 * @param to    and where it ends
 * @param asked how finely
 */
record Finely(Lengthwise works, double from, double to, Fineness asked) {

    private static final double METRE = 100;
    /** How many of the lengths that it is looked at in are short: over so little a road is furthest off midway. */
    private static final int SHORT = 8;
    /** Into how many parts a longer one is parted to see how far off the road is from the one to the next. */
    private static final int LOOKS = 8;
    /** How much longer a step is taken to be than it is, so that none is added for how a number is rounded. */
    private static final double HAIR = 1 + 1e-9;

    /** As much of a section as is reached. */
    Finely(final Lengthwise works, final Reach reached, final Fineness asked) {
        this(works, reached.from() * METRE, Math.min(works.length(), reached.to() * METRE), asked);
    }

    Breadth top() {
        final int lengths = (int) Math.max(1, Math.ceil((to - from) / asked.apart()));
        final int parted = asked.parted();
        final double step = (to - from) / (lengths * parted);
        final List<List<Spot>> lines = works.lines(step * HAIR, from, to).stream().map(side -> side.stream().map(at ->
                new Spot(at.x(), at.up(), at.z())).toList()).toList();
        final List<Integer> told = new ArrayList<>(List.of(0));
        for (int k = 0; k < lengths; k++) {
            parted(lines, k * parted, (k + 1) * parted, told);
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
        final int step = (other - one) / (other - one > SHORT ? LOOKS : 2);
        for (int at = one + step; at < other; at += step) {
            final double share = (at - one) / (double) (other - one);
            for (int k = 0; k < lines.size(); k++) {
                final List<Spot> line = lines.get(k);
                if (between(line.get(one), line.get(other), share).minus(line.get(at)).length() > asked.off() || k > 0
                        && leans(lines.get(k - 1), line, one, other, at) > asked.off()) {
                    return false;
                }
            }
        }
        return true;
    }

    /** How far off in height the road is where the two pieces meet, from the one's left to the other's right. */
    private double leans(final List<Spot> left, final List<Spot> right, final int one, final int other, final int at) {
        final double share = (at - one) / (double) (other - one);
        return Math.abs(between(left.get(at), right.get(at), share).up() - between(left.get(one), right.get(other),
                share).up());
    }

    private Spot between(final Spot one, final Spot other, final double share) {
        return one.plus(other.minus(one).times(share));
    }
}
