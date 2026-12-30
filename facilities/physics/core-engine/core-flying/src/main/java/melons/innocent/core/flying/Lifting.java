package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;

/**
 * What moves an aircraft, while a tick is worked out: how hard it is to be lifted and turned made into what each rotor
 * does, and what that comes to in the air. By one thread.
 */
interface Lifting {

    /** How heavy a cubic metre of the air is that it turns in. */
    double thick();

    /** Which way of the aircraft's own it lifts, with nothing to turn it. */
    Spot balanced(Body body);

    /** How hard it pushes {@code body} beside that, in newtons, and which way in the world. */
    Spot aside(Body body);

    /** How hard it can be counted on to lift, in newtons, its power from {@code supply}. */
    double most(Body body, Supply supply);

    /**
     * How much of how far the aircraft may lean it is to be let, as it is now, of one.
     *
     * @param ahead to go faster
     * @param back  to go slower
     */
    record Leans(double ahead, double back) {
    }

    Leans leans(Supply supply);

    /** What it does this step for what is wanted, or run down, where it {@code stands}: how many watts it takes. */
    double begun(Body body, Computer.Wants wants, boolean stands, double seconds);

    /** {@code body} pushed and turned by it, given that {@code share} of what it takes. */
    void turned(Body body, double share, double seconds);

    /** What {@code computer} wants of it for how {@code body} is {@code asked} to go. */
    default Computer.Wants wants(final Computer computer, final Body body, final Moment now, final Asked asked) {
        return computer.wants(body, now, asked);
    }

    /** The aircraft {@code seconds} on, which was {@code was}: another only where what lifts it is turned on it. */
    default Craft craft(final Craft was, final boolean stands, final double seconds) {
        return was;
    }

    /** What is hinged to it, as far as that is moved. */
    default Controls controls(final Controls was) {
        return was;
    }

    /** Its rotors as they are now. */
    List<Spin> spins();
}
