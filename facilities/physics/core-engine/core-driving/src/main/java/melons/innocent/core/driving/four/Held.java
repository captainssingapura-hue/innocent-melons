package melons.innocent.core.driving.four;

import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Going;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.motion.Spot;

/**
 * What the car's engine keeps of a car besides what every driving engine shares: where it is on its road, so far
 * along its middle and so far to the right of it, and how far its heading is turned off the road's; how fast it
 * turns; how hard its tyres pushed it along at the tick before, which is what moved its weight fore and aft; and how
 * far its body rolls and pitches on its springs, and how fast. In metres, seconds and radians; turning and rolling to
 * the right as they are more, a roll to the right being its right side down; pitching nose up as it is more.
 *
 * @param along   how far along the road's middle it is
 * @param aside   how far to the right of the road's middle
 * @param off     how far its heading is turned to the right of the road's
 * @param yaw     how fast it turns
 * @param pushed  how hard its tyres pushed it along, a second each second: below nought where they held it back
 * @param roll    how far its body rolls on its springs, from the road under it
 * @param rolling how fast that changes
 * @param pitch   how far its body pitches on its springs, nose up, from the road under it
 * @param pitching how fast that changes
 */
public record Held(double along, double aside, double off, double yaw, double pushed, double roll, double rolling,
                   double pitch, double pitching) {

    /** How many centimetres to the metre. */
    private static final double CM = 100;

    public Held {
        if (!Double.isFinite(along) || !Double.isFinite(aside) || !Double.isFinite(off) || !Double.isFinite(yaw)
                || !Double.isFinite(pushed) || !Double.isFinite(roll) || !Double.isFinite(rolling)
                || !Double.isFinite(pitch) || !Double.isFinite(pitching)) {
            throw new IllegalArgumentException("a car is somewhere, turning and rolling some way: " + along + ", "
                    + aside + ", " + yaw + ", " + roll + ", " + pitch);
        }
    }

    /** Still and level on its springs, so far along and aside, heading as the road does. */
    public Held(final double along, final double aside) {
        this(along, aside, 0, 0, 0, 0, 0, 0, 0);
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
}
