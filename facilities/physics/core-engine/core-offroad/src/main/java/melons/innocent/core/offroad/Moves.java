package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;

/**
 * Where a vehicle's middle of mass is and how the vehicle is turned, and how it goes and turns: free every way. In
 * metres, seconds and radians, in the world's frame.
 *
 * @param at     where its middle of mass is
 * @param turned how it is turned: not at all, it is upright and heads along the world
 * @param goes   how fast its middle goes, and which way
 * @param spins  how fast it turns, about the line it lies along
 */
public record Moves(Spot at, Turn turned, Spot goes, Spot spins) {

    /** Standing still there. */
    public Moves(final Spot at, final Turn turned) {
        this(at, turned, new Spot(0, 0, 0), new Spot(0, 0, 0));
    }
}
