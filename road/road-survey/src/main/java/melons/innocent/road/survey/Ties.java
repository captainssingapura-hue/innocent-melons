package melons.innocent.road.survey;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Which roads come to which others, as they are knitted together, and so where they pass over each other still.
 *
 * @param layout the roads as they were
 * @param of     which road now each of those is of
 * @param joins  which road each comes out on that does
 * @param leaves and begins from
 * @param lines  where each runs now
 */
record Ties(Layout layout, Map<String, String> of, Map<String, String> joins, Map<String, String> leaves,
            Map<String, Alignment> lines) {

    private static final double EVERY = 100;
    /** How far from where a crossing was said to be its roads are, at most, for it to be there still. */
    private static final double THERE = 2_000;
    /** How far one road runs along another, at most, where it comes to it. */
    private static final double ALONG = 9_000;

    /** Where the one passes over the other now, if what is left of both is there, and neither comes to the other. */
    Optional<Separation> still(final Separation one) {
        final String upper = of.get(one.upper());
        final String lower = of.get(one.lower());
        final Pose there = layout.lines().get(one.upper()).at(one.near().or(0.0));
        final double at = nearest(lines.get(upper), there);
        return far(lines.get(upper).at(at), there) < THERE && far(lines.get(lower).at(nearest(lines.get(lower), there)),
                there) < THERE && !met(upper, lower, there) && !met(lower, upper, there) ? Optional.of(
                        new Separation(one.name(), upper, lower, new Given.Stated<>(at), one.bridge()))
                : Optional.empty();
    }

    /** Whether it is about there that the one begins from the other, or comes out on it. */
    private boolean met(final String road, final String other, final Pose there) {
        final Alignment line = lines.get(road);
        final double at = nearest(line, there);
        return other.equals(leaves.get(road)) && at < ALONG || other.equals(joins.get(road))
                && at > line.road().length() - ALONG;
    }

    /** What runs along a road as it leaves it, or comes out on it, passes over what that does there. */
    List<Separation> along(final String branch, final List<Separation> over) {
        final List<Separation> with = new ArrayList<>();
        final Alignment line = lines.get(branch);
        final double length = line.road().length();
        for (final Separation one : over) {
            final double at = nearest(line, lines.get(one.upper()).at(one.near().or(0.0)));
            final boolean starts = one.upper().equals(leaves.get(branch)) && at < ALONG;
            final boolean ends = one.upper().equals(joins.get(branch)) && at > length - ALONG;
            final Alignment lower = lines.get(one.lower());
            if ((starts || ends) && far(line.at(at), lower.at(nearest(lower, line.at(at)))) < THERE) {
                with.add(new Separation(branch + " with " + one.name(), branch, one.lower(), new Given.Stated<>(at),
                        new Given.Derived<>()));
            }
        }
        return with;
    }

    private double far(final Pose one, final Pose other) {
        return StrictMath.hypot(one.x() - other.x(), one.z() - other.z());
    }

    /** On which side a place is of one who is {@code at} a road. */
    Side side(final Pose at, final Pose of) {
        final Sweep.Way way = new Sweep.Way(at);
        return (of.x() - at.x()) * way.z() - (of.z() - at.z()) * way.x() > 0 ? Side.RIGHT : Side.LEFT;
    }

    /** How far along {@code line} it is nearest a place. */
    double nearest(final Alignment line, final Pose to) {
        double best = 0;
        double near = Double.POSITIVE_INFINITY;
        for (double s = 0; s <= line.road().length(); s += EVERY) {
            final Pose at = line.at(s);
            final double far = StrictMath.hypot(at.x() - to.x(), at.z() - to.z());
            if (far < near) {
                near = far;
                best = s;
            }
        }
        return best;
    }
}
