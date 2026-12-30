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
 */
public record Controls(double pitch, double roll, double yaw, double power, double flaps, double brakes)
        implements Event<Machine> {

    /** How much of all the way each comes in a second. */
    private static final double SURFACES = 4;
    private static final double POWER = 0.8;
    private static final double FLAPS = 0.15;
    private static final double BRAKES = 4;

    public Controls {
        if (!(Math.abs(pitch) <= 1 && Math.abs(roll) <= 1 && Math.abs(yaw) <= 1 && power >= 0 && power <= 1
                && flaps >= 0 && flaps <= 1 && brakes >= 0 && brakes <= 1)) {
            throw new IllegalArgumentException("each control is somewhere on its way: " + pitch + ", " + roll + ", "
                    + yaw + ", " + power + ", " + flaps + ", " + brakes);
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
                        wanted.flaps, FLAPS * seconds), come(brakes, wanted.brakes, BRAKES * seconds));
    }

    private double come(final double from, final double to, final double most) {
        return from + Math.clamp(to - from, -most, most);
    }

    /** What of them turns its surfaces. */
    Levers levers() {
        return new Levers(pitch, roll, yaw, flaps);
    }
}
