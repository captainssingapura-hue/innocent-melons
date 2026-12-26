package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Step;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * A line from one end to another: out of the bend the one has, straight, round one curve, straight, and into the bend
 * the other has. The curve is as wide as there is room for, so one of the two straights is all but nothing. Part of
 * making a specification.
 *
 * @param from     the end it goes on from
 * @param to       the end it is to come to
 * @param branches the side its branches are on; it is told along the other edge
 * @param eased    how long the curve is eased into, and out of, in centimetres
 * @param ended    and the bends at its two ends
 * @param kept     how far from each end it has no curve and no change of slope, for a fork to be there
 */
record Linked(End from, End to, Side branches, double eased, double ended, double kept) implements Scalar {

    private static final double PERCENT = 100;
    private static final double WIDEST = 1e8;
    private static final double TIGHTEST = 1.0001;
    private static final int HALVED = 60;
    /** How much of the widest it could be the curve is. */
    private static final double SHARE = 0.97;

    /**
     * The line as a road called {@code name}, turning {@code turned} degrees in all, to the right above nothing: level
     * at {@code high} as far as may be, and banked so much in its curve.
     */
    Trace trace(final String name, final double turned, final Profile profile, final double high,
                final double banked) {
        final List<Step> bends = bends(turned);
        double length = 0;
        for (final Step step : bends) {
            length += step.length();
        }
        final End one = edge(from);
        final End other = edge(to);
        final double up = one.at().up() + one.slope().percent() / PERCENT * kept;
        final double last = other.at().up() - other.slope().percent() / PERCENT * kept;
        final List<Step> slopes = new ArrayList<>(List.of(new Step(kept, one.slope().percent())));
        slopes.addAll(profile.over(up, one.slope().percent(), high, last, other.slope().percent(), length - 2 * kept));
        slopes.add(new Step(kept, other.slope().percent()));
        return new Trace(name, from, branches, bends, slopes, falls(bends, banked));
    }

    /** How it bends. */
    private List<Step> bends(final double turned) {
        // the tightest there can be: all of it eased into and out of, and none of it round
        double low = TIGHTEST * eased / (left(turned) * Math.signum(turned));
        double high = WIDEST;
        if (!(low > 0) || !fits(low, turned)) {
            throw new IllegalArgumentException("no curve goes from " + from.at() + " to " + to.at() + ", turning "
                    + turned + " degrees");
        }
        for (int k = 0; k < HALVED; k++) {
            final double middle = StrictMath.sqrt(low * high);
            low = fits(middle, turned) ? middle : low;
            high = fits(middle, turned) ? high : middle;
        }
        final double radius = low * SHARE;
        final double[] straights = straights(radius, turned);
        return steps(radius, turned, straights[0], straights[1]);
    }

    private boolean fits(final double radius, final double turned) {
        if (round(radius, turned) < 0) {
            return false;
        }
        final double[] straights = straights(radius, turned);
        return Math.min(straights[0], straights[1]) >= Math.max(0, kept - ended);
    }

    /** How long the curve is round: what is left to turn after all that is eased. */
    private double round(final double radius, final double turned) {
        return left(turned) * Math.signum(turned) * radius - eased;
    }

    /** How far is left to turn, once it is out of the one end's bend and into the other's, in radians. */
    private double left(final double turned) {
        return StrictMath.toRadians(turned) - ended * (first() + last()) / 2;
    }

    private double first() {
        return edge(from).bend().value();
    }

    private double last() {
        return edge(to).bend().value();
    }

    private End edge(final End end) {
        return branches == Side.RIGHT ? end : end.along(end.lanes().width());
    }

    private List<Step> steps(final double radius, final double turned, final double one, final double other) {
        final double bend = Math.signum(turned) / radius;
        return List.of(new Step(ended, 0), new Step(one, 0), new Step(eased, bend), new Step(round(radius, turned),
                bend), new Step(eased, 0), new Step(other, 0), new Step(ended, last()));
    }

    /** How long the two straights are to be, so that it comes to the other end: each by how much that is missed. */
    private double[] straights(final double radius, final double turned) {
        final Trace none = trace(steps(radius, turned, 0, 0));
        final Pose at = edge(none.at(none.length())).at();
        final Pose end = edge(to).at();
        final double dx = end.x() - at.x();
        final double dz = end.z() - at.z();
        final double one = StrictMath.toRadians(edge(from).at().heading()) + ended * first() / 2;
        final double other = StrictMath.toRadians(edge(to).at().heading()) - ended * last() / 2;
        final double cross = StrictMath.sin(one) * StrictMath.cos(other) - StrictMath.cos(one) * StrictMath.sin(other);
        return new double[] {(dx * StrictMath.cos(other) - dz * StrictMath.sin(other)) / cross, (dz * StrictMath.sin(
                one) - dx * StrictMath.cos(one)) / cross};
    }

    private Trace trace(final List<Step> bends) {
        final End level = new End(from.at(), new Grade(0), new Crossfall(0), new Curvature(from.bend().value()), from
                .lanes());
        return new Trace("a link", level, branches, bends, List.of(), List.of());
    }

    /** As long as {@code bends}, how it falls across: to {@code banked} round its curve, from and to its ends'. */
    private List<Step> falls(final List<Step> bends, final double banked) {
        final List<Step> falls = new ArrayList<>();
        for (int k = 0; k < bends.size(); k++) {
            falls.add(new Step(bends.get(k).length(), k < 2 ? from.fall().percent() : k < 4 ? banked : to.fall()
                    .percent()));
        }
        return falls;
    }
}
