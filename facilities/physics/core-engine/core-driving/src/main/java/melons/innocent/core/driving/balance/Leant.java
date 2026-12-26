package melons.innocent.core.driving.balance;

import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Going;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.motion.Spot;

/**
 * What the balance engine keeps of a motorcycle besides what every driving engine shares: where it is on its road,
 * so far along its middle and so far to the right of it, and how far its heading is turned off the road's; how far it
 * leans from upright, how fast, and what its rider's asking has come to; and how fast it turns. In metres, seconds and
 * radians; leaning and turning to the right as they are more.
 *
 * @param along   how far along the road's middle it is
 * @param aside   how far to the right of the road's middle
 * @param off     how far its heading is turned to the right of the road's
 * @param lean    how far it and its rider lean from upright, as the earth has it
 * @param leaning how fast that changes
 * @param aimed   how far its rider's asking has come to lean it, as fast as asking may change
 * @param yaw     how fast it turns
 */
public record Leant(double along, double aside, double off, double lean, double leaning, double aimed, double yaw) {

    /** How many centimetres to the metre. */
    private static final double CM = 100;

    public Leant {
        if (!Double.isFinite(along) || !Double.isFinite(aside) || !Double.isFinite(off) || !Double.isFinite(lean)
                || !Double.isFinite(leaning) || !Double.isFinite(aimed) || !Double.isFinite(yaw)) {
            throw new IllegalArgumentException("a motorcycle is somewhere, leaning some way: " + along + ", " + aside
                    + ", " + lean);
        }
    }

    /**
     * What every driving engine shares of it, on {@code course}, going {@code speed} metres a second, having rolled
     * {@code rolled} centimetres: in centimetres, and degrees as a compass goes.
     */
    public Going going(final Course course, final double speed, final double rolled) {
        final Lie there = course.at(along);
        return new Going(new Spot(there.x(aside) * CM, there.up(aside) * CM, there.z(aside) * CM), Math.toDegrees(
                there.heading() + off), speed * CM, rolled);
    }

    /** Upright and still, so far along and aside, heading as the road does. */
    public Leant(final double along, final double aside) {
        this(along, aside, 0, 0, 0, 0, 0);
    }
}
