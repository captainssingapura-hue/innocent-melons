package melons.innocent.core.offroad;

import melons.innocent.core.touch.Hold;

/**
 * A wheel as a step leaves it, in metres, seconds, newtons and radians.
 *
 * @param up     how much higher it is on its spring than where it stands
 * @param rising how fast it rises
 * @param spins  how fast it turns, ahead as it is more
 * @param round  how far it has turned
 * @param along  how far its tyre is wound up along the way it points: that is what holds a wheel that stands still
 * @param aside  and to its right
 * @param load   what it carries; nothing, off the ground
 * @param slides how much of the most it can hold it is asked for: one, it slides from there on
 * @param hold   how it holds on what it last stood on
 */
public record Wheel(double up, double rising, double spins, double round, double along, double aside, double load,
                    double slides, Hold hold) {

    /** Standing as it stands on level ground, on what holds so. */
    Wheel(final Hold hold) {
        this(0, 0, 0, 0, 0, 0, 0, 0, hold);
    }

    /** Whether it is on anything. */
    public boolean stands() {
        return load > 0;
    }
}
