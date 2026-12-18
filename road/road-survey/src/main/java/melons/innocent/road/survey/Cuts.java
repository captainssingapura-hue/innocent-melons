package melons.innocent.road.survey;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import java.util.List;

/**
 * Where streets are cut that come to a junction, arm by arm, each arm so far out of its middle.
 *
 * @param layout the streets, as they lie
 * @param place  where they meet
 * @param arms   their cuts, the arms going round with the clock, and the cuts of each
 * @param far    how far out each arm's are
 */
record Cuts(Layout layout, Meets.Place place, List<List<Cut>> arms, double[] far) {

    /** How far apart two mouths side by side are, at least, in centimetres. */
    private static final double ROOM = 150;

    /**
     * A street cut: before the junction if it comes in, and else after it.
     *
     * @param road the street
     * @param in   whether it comes in
     * @param from how far along it what is cut off begins, the nearest the middle it may
     * @param out  which way it goes out, in degrees
     */
    record Cut(String road, boolean in, double from, double out) {

        String mouth() {
            return road + (in ? " in" : " out");
        }
    }

    /** How far its edge is from the line of {@code cut}, on {@code side} going out. */
    double edge(final Cut cut, final int arm, final Side side) {
        final Side own = cut.in() ? side == Side.RIGHT ? Side.LEFT : Side.RIGHT : side;
        return layout.lines().get(cut.road()).road().edge(own, along(arm, cut));
    }

    Sweep.Spot beside(final Pose at, final double across) {
        final double way = Math.toRadians(at.heading());
        return new Sweep.Spot(at.x() + across * StrictMath.cos(way), at.z() - across * StrictMath.sin(way));
    }

    Sweep.Way way(final double heading) {
        return new Sweep.Way(StrictMath.sin(Math.toRadians(heading)), StrictMath.cos(Math.toRadians(heading)));
    }

    /** Where {@code cut} is cut, and which way it goes out there: as far aside as its street's others leave it room. */
    Pose at(final int arm, final Cut cut) {
        final Pose at = lying(arm, cut);
        final double way = Math.toRadians(at.heading());
        final double by = aside(arm, cut);
        return new Pose(at.x() + by * StrictMath.cos(way), at.z() - by * StrictMath.sin(way), at.up(), at.heading());
    }

    /** Where it lies, whatever is beside it. */
    private Pose lying(final int arm, final Cut cut) {
        final Pose at = layout.lines().get(cut.road()).at(along(arm, cut));
        return new Pose(at.x(), at.z(), at.up(), cut.in() ? at.heading() + 180 : at.heading());
    }

    /**
     * How far to the right of where it lies {@code cut} is put, for there to be room between it and the mouths beside
     * it: nothing, if there is; and all of them together as much to the one side as to the other.
     */
    private double aside(final int arm, final Cut cut) {
        final List<Cut> beside = arms.get(arm);
        final double[] by = new double[beside.size()];
        double last = 0;
        for (int k = 1; k < by.length; k++) {
            final Pose one = lying(arm, beside.get(k - 1));
            final Pose next = lying(arm, beside.get(k));
            final Sweep.Way way = way(one.heading());
            final double gap = (next.x() - one.x()) * way.z() - (next.z() - one.z()) * way.x() - edge(beside.get(k - 1),
                    arm, Side.RIGHT) - edge(beside.get(k), arm, Side.LEFT);
            by[k] = by[k - 1] + Math.max(0, ROOM - gap);
            last = by[k];
        }
        return by[beside.indexOf(cut)] - last / 2;
    }

    /** How far along its street {@code cut} is cut: where that is as far out as its arm is. */
    double along(final int arm, final Cut cut) {
        final Alignment line = layout.lines().get(cut.road());
        double s = cut.from();
        while (out(arm, line.at(s)) < far[arm] && (cut.in() ? s > 0 : s < line.road().length())) {
            s = Math.clamp(s + (cut.in() ? -1 : 1) * Math.max(1, far[arm] - out(arm, line.at(s))), 0, line.road()
                    .length());
        }
        return s;
    }

    /** How far out of the middle a place is, the way the arm goes. */
    double out(final int arm, final Pose at) {
        final Sweep.Way way = way(arms.get(arm).getFirst().out());
        return (at.x() - place.x()) * way.x() + (at.z() - place.z()) * way.z();
    }
}
