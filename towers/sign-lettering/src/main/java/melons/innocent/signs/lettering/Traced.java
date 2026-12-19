package melons.innocent.signs.lettering;

import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.PathIterator;
import java.util.ArrayList;
import java.util.List;

/**
 * A letter's outline as rings of straight pieces: the outline made one region first, so strokes a font lets overlap
 * are one, then its curves cut into straight pieces none further from the curve than {@code flatness}, its height
 * turned to count upward, and each ring gone round so the letter is on its left: an outside against the clock, a
 * hole with it.
 *
 * @param flatness how far a straight piece may stray from the curve it stands for, in the outline's own units
 */
record Traced(double flatness) {

    /** How near two points may be and still be two. */
    private static final double SAME = 1e-9;

    /** The rings of {@code outline}, each gone round with the letter on its left. */
    List<Ring> rings(final Shape outline) {
        final List<Ring> raw = new ArrayList<>();
        final PathIterator path = new Area(outline).getPathIterator(null, flatness);
        final double[] at = new double[6];
        List<Flat> points = new ArrayList<>();
        while (!path.isDone()) {
            final int kind = path.currentSegment(at);
            if (kind == PathIterator.SEG_MOVETO) {
                kept(raw, points);
                points = new ArrayList<>();
                points.add(new Flat(at[0], -at[1]));
            } else if (kind == PathIterator.SEG_LINETO) {
                final Flat next = new Flat(at[0], -at[1]);
                if (points.isEmpty() || apart(points.getLast(), next)) {
                    points.add(next);
                }
            } else if (kind == PathIterator.SEG_CLOSE) {
                kept(raw, points);
                points = new ArrayList<>();
            }
            path.next();
        }
        kept(raw, points);
        return oriented(raw);
    }

    /** Keeps {@code points} as a ring where they make one, the last left off where it is the first again. */
    private void kept(final List<Ring> raw, final List<Flat> points) {
        final List<Flat> ring = new ArrayList<>(points);
        while (ring.size() > 1 && !apart(ring.getFirst(), ring.getLast())) {
            ring.removeLast();
        }
        if (ring.size() >= 3 && Math.abs(new Ring(ring).area()) > SAME) {
            raw.add(new Ring(ring));
        }
    }

    private boolean apart(final Flat one, final Flat other) {
        return Math.abs(one.x() - other.x()) > SAME || Math.abs(one.y() - other.y()) > SAME;
    }

    /**
     * Each ring gone round so the letter is on its left: one inside an even number of others bounds the letter from
     * outside, one inside an odd number a hole.
     */
    private List<Ring> oriented(final List<Ring> raw) {
        final List<Ring> all = new ArrayList<>();
        for (final Ring ring : raw) {
            final Flat one = ring.points().get(0);
            final Flat two = ring.points().get(1);
            final Flat spot = new Flat((one.x() + two.x()) / 2, (one.y() + two.y()) / 2);
            final long around = raw.stream().filter(other -> other != ring && other.holds(spot)).count();
            final boolean outside = around % 2 == 0;
            all.add(outside == ring.area() > 0 ? ring : ring.reversed());
        }
        return all;
    }
}
