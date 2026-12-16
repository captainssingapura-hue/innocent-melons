package melons.innocent.road.survey;

import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.Pose;

/**
 * The line of a road being drawn from a little before where it is changed on: what is before that stays as it is, and
 * need not be laid out again each time something after it is tried.
 */
final class Reach {

    /** How far before where a road is changed that shows at most, in how it is eased from one bend to the next. */
    private static final double SHOWS = 30_000;
    /** How far apart along it its heading is summed up, and where between two such places it is looked at. */
    private static final double APART = 1_000;
    private static final double[] LOOKS = {-0.906179845938664, -0.538469310105683, 0, 0.538469310105683,
        0.906179845938664};
    private static final double[] COUNTS = {0.236926885056189, 0.478628670499366, 0.568888888888889,
        0.478628670499366, 0.236926885056189};

    private final Drawn road;
    /** How far along the road what stays as it is goes; and where it is there. */
    private final double held;
    private final Pose there;

    /** {@code road}'s, from piece {@code changed} on. */
    Reach(final Drawn road, final int changed) {
        this.road = road;
        this.held = Math.max(0, road.of(road.begins(changed)) - SHOWS);
        this.there = held == 0 ? road.start() : road.line().at(held);
    }

    /** Where what was {@code s} along the road is now. */
    Pose at(final double s) {
        final Worked worked = road.worked();
        // a road all but as short as its first change of bend is in the midst of that at its very start
        final double heading = Math.toRadians(there.heading()) - (held == 0 ? 0 : worked.turned(held));
        final double to = road.of(s);
        final int steps = (int) Math.max(1, Math.ceil((to - held) / APART));
        final double half = (to - held) / steps / 2;
        double x = there.x();
        double z = there.z();
        for (int step = 0; step < steps; step++) {
            for (int k = 0; k < LOOKS.length; k++) {
                final double goes = heading + worked.turned(held + (2 * step + 1 + LOOKS[k]) * half);
                x += half * COUNTS[k] * StrictMath.sin(goes);
                z += half * COUNTS[k] * StrictMath.cos(goes);
            }
        }
        return new Pose(x, z, 0, Math.toDegrees(heading + worked.turned(to)));
    }
}
