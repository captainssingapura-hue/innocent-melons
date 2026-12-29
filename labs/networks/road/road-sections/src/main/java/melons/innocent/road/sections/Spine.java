package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;

/**
 * The edge of a fork that nothing leaves: a line whose bend changes evenly, and which every other place of the fork is
 * told from, so far along it and so far in from it, toward the side the branch is on. Bends are above nothing toward
 * that side.
 *
 * @param x      where it begins, across the map
 * @param z      and along it
 * @param way    which way it heads there, in radians round from along the map toward across it
 * @param inward 1 where in from it is to its right, -1 where that is to its left
 * @param from   how sharply it bends where it begins
 * @param to     and where it ends
 * @param length how long it is
 * @param knots  places evenly along it, worked out once, each from the one before
 */
record Spine(double x, double z, double way, int inward, double from, double to, double length, List<Spot> knots)
        implements Scalar {

    /** How far apart its knots are, at most, in centimetres. */
    private static final double APART = 1_000;
    /** Where between two places its heading is looked at, and how much each look counts. */
    private static final double[] LOOKS = {0, 0.538469310105683, 0.906179845938664};
    private static final double[] COUNTS = {0.568888888888889, 0.478628670499366, 0.236926885056189};
    private static final int CLOSER = 8;
    /** Of how many knots one is looked at first. */
    private static final int FEW = 32;
    private static final double CLOSE = 1e-9;

    /** A place on the map. */
    record Spot(double x, double z) implements Scalar {
    }

    /** A place told from it: so far along it, and so far in from it. */
    record Told(double along, double in) implements Scalar {
    }

    Spine {
        knots = List.copyOf(knots);
    }

    Spine(final double x, final double z, final double way, final int inward, final double from, final double to,
          final double length) {
        this(x, z, way, inward, from, to, length, new Spine(x, z, way, inward, from, to, length, List.of(new Spot(x,
                z))).laid());
    }

    /** How sharply it bends {@code s} along it. */
    double bend(final double s) {
        return from + (to - from) * s / length;
    }

    /** Which way it heads there, in radians. */
    double heading(final double s) {
        return way + inward * (from * s + (to - from) * s * s / (2 * length));
    }

    /** The place {@code in} from it, {@code s} along it. */
    Spot at(final double s, final double in) {
        final double apart = length / (knots.size() - 1);
        final int knot = Math.clamp((int) (s / apart), 0, knots.size() - 1);
        final Spot on = going(knots.get(knot), knot * apart, s);
        final double heading = heading(s);
        return new Spot(on.x() + inward * in * StrictMath.cos(heading), on.z() - inward * in
                * StrictMath.sin(heading));
    }

    /** A place on the map told from it: from the place of it nearest there. */
    Told told(final double px, final double pz) {
        return told(px, pz, 0, knots.size() - 1);
    }

    /** The same, about its knots from the {@code first} to the {@code last} alone: it may come by more than once. */
    Told told(final double px, final double pz, final int first, final int last) {
        return nearer(px, pz, nearest(px, pz, first, last) * length / (knots.size() - 1));
    }

    /** The same, about {@code from} along it: from there on it is gone nearer to. */
    Told nearer(final double px, final double pz, final double from) {
        double s = from;
        double in = 0;
        for (int k = 0; k < CLOSER; k++) {
            final Spot on = at(s, 0);
            final double heading = heading(s);
            final double ahead = (px - on.x()) * StrictMath.sin(heading) + (pz - on.z()) * StrictMath.cos(heading);
            in = inward * ((px - on.x()) * StrictMath.cos(heading) - (pz - on.z()) * StrictMath.sin(heading));
            if (Math.abs(ahead) < CLOSE) {
                break;
            }
            s += ahead / (1 - bend(s) * in);
        }
        return new Told(s, in);
    }

    /** Which of its knots is nearest to a place. */
    private int nearest(final double px, final double pz, final int first, final int last) {
        final double apart = Math.max(length / (knots.size() - 1), CLOSE);
        int best = first;
        for (int k = first; k <= last; k += FEW) {
            best = far(k, px, pz) < far(best, px, pz) ? k : best;
        }
        double nearest = far(best, px, pz);
        for (int k = first; k <= last;) {
            final double off = far(k, px, pz);
            if (off < nearest || off == nearest && k < best) {
                nearest = off;
                best = k;
            }
            // the next ones are nearer by no more than they are along, so none nearer than that is passed over
            k += Math.max(1, (int) ((off - nearest) / apart));
        }
        return best;
    }

    private double far(final int knot, final double px, final double pz) {
        final double dx = px - knots.get(knot).x();
        final double dz = pz - knots.get(knot).z();
        return Math.sqrt(dx * dx + dz * dz);
    }

    private List<Spot> laid() {
        final int steps = (int) Math.max(1, Math.ceil(length / APART));
        final List<Spot> laid = new ArrayList<>(List.of(new Spot(x, z)));
        for (int k = 0; k < steps; k++) {
            laid.add(going(laid.getLast(), k * length / steps, (k + 1) * length / steps));
        }
        return laid;
    }

    /** The place {@code to} along it, from {@code on}, which is {@code from} along it. */
    private Spot going(final Spot on, final double begun, final double ended) {
        final double middle = (begun + ended) / 2;
        final double half = (ended - begun) / 2;
        double across = 0;
        double along = 0;
        for (int k = 0; k < LOOKS.length; k++) {
            for (final int side : k == 0 ? new int[] {1} : new int[] {-1, 1}) {
                final double heading = heading(middle + side * half * LOOKS[k]);
                across += COUNTS[k] * StrictMath.sin(heading);
                along += COUNTS[k] * StrictMath.cos(heading);
            }
        }
        return new Spot(on.x() + half * across, on.z() + half * along);
    }
}
