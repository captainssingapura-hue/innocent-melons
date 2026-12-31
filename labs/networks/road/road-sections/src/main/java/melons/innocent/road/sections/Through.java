package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

/**
 * The road that leads at a fork, by itself: its far edge, which nothing leaves or joins, and how high it is all across
 * it. Slopes and falls are in shares; it falls toward the side the branch is on above nothing.
 *
 * @param spine  its far edge
 * @param up     how high that begins
 * @param rises  how it rises along there
 * @param risen  and where it ends
 * @param falls  how it falls across where it begins
 * @param fallen and where it ends
 * @param going  how fast that is changing where it begins, for each centimetre
 * @param ending and where it ends
 */
record Through(Spine spine, double up, double rises, double risen, double falls, double fallen, double going,
               double ending) implements Scalar {

    private static final double PERCENT = 100;

    /** The road that comes in by {@code far}, told along its far edge, and goes on as {@code run} has it. */
    private Through(final End far, final Run run, final int inward) {
        this(new Spine(far.at().x(), far.at().z(), StrictMath.toRadians(far.at().heading()), inward, inward
                * far.bend().value(), inward * run.bend().value(), run.length()), far.at().up(), far.slope().percent()
                        / PERCENT, run.slope().percent() / PERCENT, inward * far.fall().percent() / PERCENT, inward
                                * run.fall().percent() / PERCENT, inward * run.going() / PERCENT, inward * run.ending()
                                        / PERCENT);
    }

    /** The road that comes in by {@code from}, with a branch on {@code side} of it. */
    Through(final End from, final Run run, final Side side) {
        this(side == Side.RIGHT ? from : from.along(from.lanes().width()), run, side.sign());
    }

    /** From nothing where it begins to one where it ends, gently at both. */
    double eased(final double s) {
        final double t = Math.clamp(s / spine.length(), 0, 1);
        return t * t * (3 - 2 * t);
    }

    /** How it falls across so far along: from the one fall to the other, beginning and ending as fast as is said. */
    private double falling(final double s) {
        final double length = spine.length();
        final double t = Math.clamp(s / length, 0, 1);
        return falls + (fallen - falls) * eased(s) + length * t * (1 - t) * (going * (1 - t) - ending * t);
    }

    /** And how fast that changes there. */
    private double changing(final double s) {
        final double length = spine.length();
        final double t = Math.clamp(s / length, 0, 1);
        return (fallen - falls) * 6 * t * (1 - t) / length + going * (1 - t) * (1 - 3 * t) + ending * t * (3 * t - 2);
    }

    /** How high it is so far along and in. */
    double high(final double s, final double in) {
        return up + rises * s + (risen - rises) * s * s / (2 * spine.length()) - falling(s) * in;
    }

    /** How it lies there. */
    Lies lies(final double s, final double in) {
        final double length = spine.length();
        // a line so far in from its far edge is shorter or longer than that, as it bends
        final double onward = (rises + (risen - rises) * s / length - changing(s) * in) / (1 - spine.bend(s) * in);
        final double inward = -spine.inward() * falling(s);
        final double heading = spine.heading(s);
        return new Lies(high(s, in), onward * StrictMath.sin(heading) + inward * StrictMath.cos(heading), onward
                * StrictMath.cos(heading) - inward * StrictMath.sin(heading));
    }

    /** The end it goes out by, {@code lanes} across it. */
    End end(final Lanes lanes) {
        final double s = spine.length();
        final int inward = spine.inward();
        final Spine.Spot at = spine.at(s, 0);
        final End far = new End(new Pose(at.x(), at.z(), high(s, 0), StrictMath.toDegrees(spine.heading(s))),
                new Grade(risen * PERCENT), new Crossfall(inward * fallen * PERCENT), new Curvature(inward
                        * spine.to()), lanes);
        return inward > 0 ? far : far.along(-lanes.width());
    }
}
