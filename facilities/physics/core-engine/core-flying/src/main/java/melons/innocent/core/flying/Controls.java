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
                       double legs, double tail, double spoils,
                       double pushes)
        implements Event<Machine> {

    /** How much of all the way each comes in a second. */
    private static final double SURFACES = 4;
    private static final double POWER = 0.8;
    private static final double FLAPS = 0.15;
    /** Those of what jets push, which are large. */
    private static final double SLOWLY = 0.04;
    private static final double BRAKES = 4;
    private static final double LEGS = 0.1;
    private static final double TAIL = 0.1;
    private static final double SPOILS = 0.8;
    private static final double PUSHES = 0.4;

    /** With its legs down, its tail as it was made. */
    public Controls(final double pitch, final double roll, final double yaw, final double power, final double flaps,
                    final double brakes) {
        this(pitch, roll, yaw, power, flaps, brakes, 1, 0, 0, 0);
    }

    /** The same with its legs so far down. */
    public Controls legged(final double down) {
        return new Controls(pitch, roll, yaw, power, flaps, brakes, down, tail, spoils, pushes);
    }

    /** The same with its tail turned so far. */
    public Controls tailed(final double turned) {
        return new Controls(pitch, roll, yaw, power, flaps, brakes, legs, turned, spoils, pushes);
    }

    /** The same with what spoils its lift so far open. */
    public Controls spoiled(final double open) {
        return new Controls(pitch, roll, yaw, power, flaps, brakes, legs, tail, open, pushes);
    }

    /** The same with what its jets blow turned ahead so far, to hold it back. */
    public Controls pushing(final double ahead) {
        return new Controls(pitch, roll, yaw, power, flaps, brakes, legs, tail, spoils, ahead);
    }

    /** The same with its wheels braked so hard. */
    public Controls braked(final double hard) {
        return new Controls(pitch, roll, yaw, power, flaps, hard, legs, tail, spoils, pushes);
    }

    /** The same with its flaps so far down. */
    public Controls flapped(final double down) {
        return new Controls(pitch, roll, yaw, power, down, brakes, legs, tail, spoils, pushes);
    }

    public Controls {
        if (!(Math.abs(pitch) <= 1 && Math.abs(roll) <= 1 && Math.abs(yaw) <= 1 && power >= 0 && power <= 1
                && flaps >= 0 && flaps <= 1 && brakes >= 0 && brakes <= 1 && legs >= 0 && legs <= 1
                && Math.abs(tail) <= 1 && spoils >= 0 && spoils <= 1
                && pushes >= 0 && pushes <= 1)) {
            throw new IllegalArgumentException("each control is somewhere on its way: " + pitch + ", " + roll + ", "
                    + yaw + ", " + power + ", " + flaps + ", " + brakes + ", " + legs + ", " + tail + ", " + spoils
                    + ", " + pushes);
        }
    }

    /** All let go, no power, the wheels braked: as it is left standing. */
    public Controls() {
        this(0, 0, 0, 0, 0, 1);
    }

    /** Where they are {@code seconds} on, on their way to {@code wanted}, of what is pushed by {@code jets} or not. */
    Controls toward(final Controls wanted, final double seconds, final boolean jets) {
        return new Controls(come(pitch, wanted.pitch, SURFACES * seconds), come(roll, wanted.roll, SURFACES * seconds),
                come(yaw, wanted.yaw, SURFACES * seconds), come(power, wanted.power, POWER * seconds), come(flaps,
                        wanted.flaps, (jets ? SLOWLY : FLAPS) * seconds), come(brakes, wanted.brakes, BRAKES * seconds),
                                come(legs, wanted.legs, LEGS * seconds), come(tail, wanted.tail, TAIL * seconds),
                                        come(spoils, wanted.spoils, SPOILS * seconds),
                                                come(pushes, wanted.pushes, PUSHES * seconds));
    }

    private double come(final double from, final double to, final double most) {
        return from + Math.clamp(to - from, -most, most);
    }

    /** What of them turns its surfaces. */
    Levers levers() {
        return new Levers(pitch, roll, yaw, flaps, tail, spoils);
    }
}
