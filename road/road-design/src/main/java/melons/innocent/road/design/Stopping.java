package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds where a road ends and others go on from it, or begins where others come into it, with more lanes than they
 * have and too short for those to close: that they close before then is for whoever builds it to see to, if there is
 * the road to do it in.
 *
 * @param layout the roads
 */
record Stopping(Layout layout) implements Scalar {

    /** How near its end others go on from a road; how little wider it may be; and how long a lane takes to close. */
    private static final double END = 20_000;
    private static final double WIDER = 50;
    private static final double LANE = 350;
    private static final double CLOSING = 8_000;

    List<Fault> faults() {
        final List<Fault> faults = new ArrayList<>();
        for (final Alignment line : layout.lines().values()) {
            if (line.road().road().finish() instanceof End.Free) {
                end(line, true, faults);
            }
            if (line.road().road().start() instanceof End.Placed) {
                end(line, false, faults);
            }
        }
        return faults;
    }

    private void end(final Alignment line, final boolean far, final List<Fault> faults) {
        final String road = line.road().road().name();
        final double length = line.road().length();
        final double at = far ? length : 0;
        final double edgeLeft = -line.road().edge(Side.LEFT, at);
        final double edgeRight = line.road().edge(Side.RIGHT, at);
        double left = Double.POSITIVE_INFINITY;
        double right = Double.NEGATIVE_INFINITY;
        String other = "";
        for (final Fork fork : layout.network().forks()) {
            final Forked forked = fork.road().equals(road) && Math.abs(fork.at() - at) < END
                    ? layout.forked(fork).orElseThrow() : null;
            if (forked != null && forked.leaving() == far && Math.abs(fork.at() - at) < forked.branch().length()) {
                final Alignment branch = layout.lines().get(forked.branch().road().name());
                final double on = far ? at - fork.at() : branch.road().length() - fork.at();
                final double from = across(line.at(at), branch.at(on), -branch.road().edge(Side.LEFT, on));
                final double to = across(line.at(at), branch.at(on), branch.road().edge(Side.RIGHT, on));
                // one that has parted from it by then does not go on from it, but left it before
                if (from < edgeRight && to > edgeLeft) {
                    other = branch.road().road().name();
                    left = Math.min(left, from);
                    right = Math.max(right, to);
                }
            }
        }
        final double wider = Math.max(0, left - edgeLeft) + Math.max(0, edgeRight - right);
        final double closes = length / CLOSING * LANE;
        if (!other.isEmpty() && wider > WIDER && wider > closes) {
            faults.add(new Fault(Fault.Kind.STOPS, road, other, at, at, wider, closes));
        }
    }

    /** How far across from {@code from} a place {@code u} across from {@code other} is. */
    private double across(final Pose from, final Pose other, final double u) {
        final double way = Math.toRadians(other.heading());
        final double heading = Math.toRadians(from.heading());
        return (other.x() + u * StrictMath.cos(way) - from.x()) * StrictMath.cos(heading)
                - (other.z() - u * StrictMath.sin(way) - from.z()) * StrictMath.sin(heading);
    }
}
