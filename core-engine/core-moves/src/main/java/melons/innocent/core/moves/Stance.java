package melons.innocent.core.moves;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * How a figure's feet may be set down beside the line it goes along: how wide a foot is, and how far out to either side
 * one reaches. What is under the line itself need hold nothing. A place holds the figure where there are two spots
 * across the line, each a foot wide and neither over the other, with the line between them or no more than half a foot
 * outside: both on one broad surface, on one a little over two feet wide, or a foot on each of two planks.
 *
 * @param foot  how wide a foot is, in centimetres
 * @param reach how far out from the line the outer side of a foot may be
 */
public record Stance(double foot, double reach) {

    /** How far apart spots are looked at across the line, of a foot's width, and how finely an edge is found. */
    private static final double APART = 0.25;
    private static final double FINE = 0.1;

    /** What there is across the line: the surface so far to its right, where a foot may be there. */
    public interface Across {

        /** The surface {@code aside} centimetres right of the line; less than nothing, left of it. */
        Optional<Found> at(double aside);
    }

    /**
     * Where the middles of the feet are, right of the line; less than nothing, left of it.
     *
     * @param left  the left foot's
     * @param right the right foot's
     */
    public record Feet(double left, double right) {
    }

    /** A stretch across the line that holds a foot: the furthest left and right the foot's middle may be on it. */
    private record Band(double least, double most) {
    }

    /** Where its feet go on what is {@code across}, as near under it as they can, if anywhere. */
    public Optional<Feet> on(final Across across) {
        // on broad ground, which is nearly always, the two sides and the middle tell
        if (across.at(-foot).isPresent() && across.at(0).isPresent() && across.at(foot).isPresent()) {
            return Optional.of(new Feet(-foot / 2, foot / 2));
        }
        final List<Band> bands = bands(across);
        Optional<Feet> best = Optional.empty();
        for (int one = 0; one < bands.size(); one++) {
            for (int other = one; other < bands.size(); other++) {
                final Optional<Feet> feet = feet(bands.get(one), bands.get(other));
                if (feet.isPresent() && (best.isEmpty() || apart(feet.get()) < apart(best.get()))) {
                    best = feet;
                }
            }
        }
        return best;
    }

    private double apart(final Feet feet) {
        return feet.right() - feet.left();
    }

    /** The left foot on one band and the right on another, or both on one, if they go there. */
    private Optional<Feet> feet(final Band one, final Band other) {
        double left = Math.clamp(-foot / 2, one.least(), one.most());
        double right = Math.clamp(foot / 2, other.least(), other.most());
        if (right - left < foot) {
            left = Math.max(one.least(), right - foot);
            right = Math.max(right, left + foot);
        }
        final boolean held = right <= other.most() + 2 * FINE && left <= foot / 2 && right >= -foot / 2;
        return held ? Optional.of(new Feet(left, right)) : Optional.empty();
    }

    /** Every stretch across the line, within reach, broad enough for a foot. */
    private List<Band> bands(final Across across) {
        final List<Band> bands = new ArrayList<>();
        final double apart = foot * APART;
        double last = -reach;
        boolean on = across.at(last).isPresent();
        double from = last;
        while (last < reach) {
            final double next = Math.min(reach, last + apart);
            final boolean then = across.at(next).isPresent();
            if (then != on) {
                final double edge = edge(across, on ? last : next, on ? next : last);
                if (on) {
                    band(bands, from, edge);
                }
                from = edge;
            }
            on = then;
            last = next;
        }
        if (on) {
            band(bands, from, reach);
        }
        return bands;
    }

    private void band(final List<Band> bands, final double from, final double to) {
        if (to - from >= foot - 2 * FINE) {
            bands.add(new Band(from + foot / 2, Math.max(from + foot / 2, to - foot / 2)));
        }
    }

    /** The last place there is something, between one where there is, {@code in}, and one where there is not. */
    private double edge(final Across across, final double in, final double out) {
        double there = in;
        double not = out;
        while (Math.abs(not - there) > FINE) {
            final double middle = (there + not) / 2;
            if (across.at(middle).isPresent()) {
                there = middle;
            } else {
                not = middle;
            }
        }
        return there;
    }
}
