package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.function.DoubleFunction;

/**
 * A solid spiral ramp: a deck that climbs evenly as it goes round the upright through its frame's middle, level across,
 * its top at nothing where it begins, which is ahead along the frame, and going round toward across. It is one smooth
 * solid, with no pieces and no joints.
 *
 * <p>Cut by an upright plane through the middle it is an oblong, so the nearest of it lies in one such cut, and how
 * near is found by trying cuts: coarsely on each turn that may be nearest, and then ever closer about the best.
 *
 * @param inner how far its inner edge is from the middle, in centimetres
 * @param outer how far its outer edge is
 * @param thick how thick it is, straight down
 * @param rise  how far it climbs in a turn
 * @param turns how many turns it goes
 */
public record Spiral(double inner, double outer, double thick, double rise, double turns) implements Form {

    private static final double ROUND = 2 * Math.PI;
    /** How many cuts of a turn are tried before the best is closed in on, and how often it is closed in on. */
    private static final int CUTS = 16;
    private static final int CLOSER = 44;
    private static final int FEW = 4;
    /** How near together two cuts are, at the spot, for nothing to come of closing in further, in centimetres. */
    private static final double FINE = 1e-5;
    private static final double GOLDEN = (Math.sqrt(5) - 1) / 2;

    public Spiral {
        if (!(inner > 0 && outer > inner && thick > 0 && rise > thick && turns > 0)) {
            throw new IllegalArgumentException("a ramp round something, and not into itself: from " + inner + " to "
                    + outer + ", " + thick + " thick, climbing " + rise + " in a turn, " + turns + " turns");
        }
    }

    /** The box round it. */
    public Bounds bounds() {
        return new Bounds(new Spot(-outer, -thick, -outer), new Spot(outer, rise * turns, outer));
    }

    /** How high its top is {@code round} from where it begins, in radians. */
    public double top(final double round) {
        return rise * round / ROUND;
    }

    /** A spot, as it lies round the middle: how far out, how far round, and how high. */
    private record Lying(double out, double round, double up) {
    }

    @Override
    public Off off(final Spot spot) {
        final double out = Math.hypot(spot.across(), spot.along());
        final double round = Math.atan2(spot.across(), spot.along());
        final Lying lying = new Lying(out, round < 0 ? round + ROUND : round, spot.up());
        final boolean within = within(lying);
        final Spot near = within ? skin(spot, lying) : nearest(spot, lying, at -> cut(spot, at));
        final Spot way = within ? near.minus(spot) : spot.minus(near);
        final double far = way.length();
        // at the surface itself there is no way between the two, and a hair beside it there is
        return far > 1e-5 ? new Off(within ? -far : far, way.times(1 / far)) : new Off(0, facing(lying));
    }

    private boolean within(final Lying lying) {
        if (lying.out() <= inner || lying.out() >= outer) {
            return false;
        }
        for (double at = lying.round(); at < turns * ROUND; at += ROUND) {
            if (lying.up() < top(at) && lying.up() > top(at) - thick) {
                return true;
            }
        }
        return false;
    }

    /** The spot so far out, so far round and so high. */
    private Spot spot(final double out, final double round, final double up) {
        return new Spot(Math.sin(round) * out, up, Math.cos(round) * out);
    }

    /** How far along the cut {@code round} from the beginning {@code spot} lies, kept to the deck's breadth. */
    private double across(final Spot spot, final double round) {
        return Math.clamp(spot.across() * Math.sin(round) + spot.along() * Math.cos(round), inner, outer);
    }

    /** The nearest to {@code spot} of the cut {@code round} from the beginning. */
    private Spot cut(final Spot spot, final double round) {
        return spot(across(spot, round), round, Math.clamp(spot.up(), top(round) - thick, top(round)));
    }

    /**
     * The nearest to {@code spot} of all that {@code at} gives for how far round. The cut that {@code spot} lies in
     * itself is tried first, on each turn; nothing is nearer than that but what is as few degrees from it as that is far off,
     * so by the ramp only a little of it is gone through, and far from it all.
     */
    private Spot nearest(final Spot spot, final Lying lying, final DoubleFunction<Spot> at) {
        final double all = turns * ROUND;
        Spot best = at.apply(Math.clamp(lying.round(), 0, all));
        double least = best.minus(spot).length();
        for (double here = lying.round() + ROUND; here < all; here += ROUND) {
            final Spot other = at.apply(here);
            if (other.minus(spot).length() < least) {
                best = other;
                least = other.minus(spot).length();
            }
        }
        // from a turn before the first: just short of where the ramp begins is as near to it as just past
        for (double here = lying.round() - ROUND; here < all + ROUND; here += ROUND) {
            final double round = least < lying.out() ? Math.asin(least / lying.out()) + 1e-9 : Math.PI;
            final double from = Math.max(0, here - round);
            final double to = Math.min(all, here + round);
            // no nearer than the turn's own heights are over so much of it
            final double over = Math.max(top(here - round) - thick - lying.up(), lying.up() - top(here + round));
            if (over < least && from <= to) {
                final Spot found = nearest(spot, at, from, to);
                if (found.minus(spot).length() < least) {
                    best = found;
                    least = found.minus(spot).length();
                }
            }
        }
        return best;
    }

    private Spot nearest(final Spot spot, final DoubleFunction<Spot> at, final double from, final double to) {
        final int cuts = to - from > 1 ? CUTS : FEW;
        final double step = (to - from) / cuts;
        double best = from;
        double least = Double.POSITIVE_INFINITY;
        for (int cut = 0; cut <= cuts; cut++) {
            final double far = at.apply(from + cut * step).minus(spot).length();
            if (far < least) {
                least = far;
                best = from + cut * step;
            }
        }
        double low = Math.max(from, best - step);
        double high = Math.min(to, best + step);
        double one = high - (high - low) * GOLDEN;
        double other = low + (high - low) * GOLDEN;
        double ones = at.apply(one).minus(spot).length();
        double others = at.apply(other).minus(spot).length();
        for (int closer = 0; closer < CLOSER && (high - low) * lying(spot) > FINE; closer++) {
            if (ones < others) {
                high = other;
                other = one;
                others = ones;
                one = high - (high - low) * GOLDEN;
                ones = at.apply(one).minus(spot).length();
            } else {
                low = one;
                one = other;
                ones = others;
                other = low + (high - low) * GOLDEN;
                others = at.apply(other).minus(spot).length();
            }
        }
        final Spot found = at.apply((low + high) / 2);
        return found.minus(spot).length() < least ? found : at.apply(best);
    }

    /** The nearest of the surface to {@code spot}, which is within it: its edges, its ends, its top or beneath. */
    private Spot skin(final Spot spot, final Lying lying) {
        Spot best = spot(lying.out() - inner < outer - lying.out() ? inner : outer, lying.round(), lying.up());
        final double all = turns * ROUND;
        for (final double end : new double[] {0, all}) {
            best = nearer(spot, best, cut(spot, end));
        }
        best = nearer(spot, best, nearest(spot, lying, at -> spot(across(spot, at), at, top(at))));
        return nearer(spot, best, nearest(spot, lying, at -> spot(across(spot, at), at, top(at) - thick)));
    }

    private double lying(final Spot spot) {
        return Math.max(inner, Math.hypot(spot.across(), spot.along()));
    }

    private Spot nearer(final Spot spot, final Spot one, final Spot other) {
        return one.minus(spot).length() <= other.minus(spot).length() ? one : other;
    }

    /** Which way the surface faces at a spot that is on it. */
    private Spot facing(final Lying lying) {
        final Spot outward = spot(1, lying.round(), 0);
        if (Math.abs(lying.out() - outer) < 2e-5) {
            return outward;
        }
        if (Math.abs(lying.out() - inner) < 2e-5) {
            return outward.times(-1);
        }
        final Spot along = spot(1, lying.round() + Math.PI / 2, rise / ROUND / lying.out());
        final Spot up = outward.cross(along).unit();
        for (double at = lying.round(); at < turns * ROUND + 1e-6; at += ROUND) {
            if (Math.abs(lying.up() - top(at)) < 2e-5) {
                return up;
            }
            if (Math.abs(lying.up() - top(at) + thick) < 2e-5) {
                return up.times(-1);
            }
        }
        return new Spot(along.across(), 0, along.along()).times(lying.up() > rise * turns / 2 ? 1 : -1);
    }
}
