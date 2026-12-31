package melons.innocent.core.flying;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.step.Event;
import melons.innocent.core.wing.Levers;

/**
 * All that whoever flies an aeroplane has to fly it by, and how far each is moved, of all the way: as the engine is
 * told where they are to be, and as they are, for they take a while to come there.
 *
 * @param pitch  the stick back, one, or forward, less one
 * @param roll   to the right, or the left
 * @param yaw    the right pedal, or the left
 * @param power  the power's lever, from nought to one
 * @param flaps  the flaps' lever, from nought to one
 * @param brakes how hard its wheels are braked, from nought to one
 * @param legs   how far its legs are let down, where they fold, from nought to one
 * @param tail   how far the whole of its tail is turned, where that turns, for its stick to stand easy: as the stick
 *               back would have it, one, or forward, less one
 */
public record Controls(double pitch, double roll, double yaw, double power, double flaps, double brakes,
                       double legs, double tail)
        implements Event<Machine> {

    /** How much of all the way each comes in a second. */
    private static final double SURFACES = 4;
    private static final double POWER = 0.8;
    private static final double FLAPS = 0.15;
    private static final double BRAKES = 4;
    private static final double LEGS = 0.1;
    private static final double TAIL = 0.1;

    /** With its legs down, its tail as it was made. */
    public Controls(final double pitch, final double roll, final double yaw, final double power, final double flaps,
                    final double brakes) {
        this(pitch, roll, yaw, power, flaps, brakes, 1, 0);
    }

    /** The same with its legs so far down. */
    public Controls legged(final double down) {
        return new Controls(pitch, roll, yaw, power, flaps, brakes, down, tail);
    }

    /** The same with its tail turned so far. */
    public Controls tailed(final double turned) {
        return new Controls(pitch, roll, yaw, power, flaps, brakes, legs, turned);
    }

    public Controls {
        if (!(Math.abs(pitch) <= 1 && Math.abs(roll) <= 1 && Math.abs(yaw) <= 1 && power >= 0 && power <= 1
                && flaps >= 0 && flaps <= 1 && brakes >= 0 && brakes <= 1 && legs >= 0 && legs <= 1
                && Math.abs(tail) <= 1)) {
            throw new IllegalArgumentException("each control is somewhere on its way: " + pitch + ", " + roll + ", "
                    + yaw + ", " + power + ", " + flaps + ", " + brakes + ", " + legs + ", " + tail);
        }
    }

    /** All let go, no power, the wheels braked: as it is left standing. */
    public Controls() {
        this(0, 0, 0, 0, 0, 1);
    }

    /** Where they are {@code seconds} on, on their way to {@code wanted}. */
    Controls toward(final Controls wanted, final double seconds) {
        return new Controls(come(pitch, wanted.pitch, SURFACES * seconds), come(roll, wanted.roll, SURFACES * seconds),
                come(yaw, wanted.yaw, SURFACES * seconds), come(power, wanted.power, POWER * seconds), come(flaps,
                        wanted.flaps, FLAPS * seconds), come(brakes, wanted.brakes, BRAKES * seconds),
                                come(legs, wanted.legs, LEGS * seconds), come(tail, wanted.tail, TAIL * seconds));
    }

    private double come(final double from, final double to, final double most) {
        return from + Math.clamp(to - from, -most, most);
    }

    /** What of them turns its surfaces. */
    Levers levers() {
        return new Levers(pitch, roll, yaw, flaps, tail);
    }
}
