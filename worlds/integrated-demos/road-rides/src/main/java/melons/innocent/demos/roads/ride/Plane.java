package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Lie;

/**
 * The road just under a motorcycle that keeps to no line: flat as it lies there, going on straight the way the
 * motorcycle heads, and {@link #HERE} along it is where that is. In metres and radians.
 *
 * @param x       how far across the world it is
 * @param z       and how far along
 * @param up      how high
 * @param heading which way the motorcycle heads
 * @param climb   how much the road rises for a metre that way
 * @param tilt    how much it falls for a metre to the right
 */
record Plane(double x, double z, double up, double heading, double climb, double tilt) implements Course {

    static final double HERE = 500;
    /** Wide enough that a step never comes to its side: where the road ends is asked of the road. */
    private static final double WIDE = 20;

    @Override
    public double length() {
        return 2 * HERE;
    }

    @Override
    public Lie at(final double along) {
        final double on = Math.clamp(along, 0, length()) - HERE;
        return new Lie(x + on * Math.sin(heading), z + on * Math.cos(heading), up + on * climb, heading, 0, climb, tilt,
                WIDE, WIDE);
    }
}
