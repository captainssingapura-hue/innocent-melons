package melons.innocent.core.flying;

import melons.innocent.core.motion.Spot;

/**
 * How much of what is wanted of a whole aircraft one of its rotors is to do, in newtons.
 *
 * @param lifts for each newton all of them are to lift with together
 * @param turns for each newton metre it is to be turned with about each of its own ways
 */
public record Share(double lifts, Spot turns) {

    /** How hard it is to lift, for {@code all} to be lifted with, and {@code by} to be turned with. */
    double of(final double all, final Spot by) {
        return lifts * all + turns.dot(by);
    }
}
