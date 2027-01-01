package melons.innocent.core.wing;

import java.util.List;

import melons.innocent.core.air.Air;
import melons.innocent.core.motion.Spot;

/**
 * How an aircraft goes through the air at a moment, in its own ways, from its middle of mass.
 *
 * @param goes   how fast its middle goes, in metres a second
 * @param spins  how fast it turns, in radians a second
 * @param thick  how heavy a cubic metre of the air is
 * @param washes how much faster each propeller blows the air back behind it
 * @param near   how much of what its wings push down they still can, so near the ground: all of it, one
 */
public record Flow(Spot goes, Spot spins, double thick, List<Double> washes, double near) {

    public Flow {
        washes = List.copyOf(washes);
    }

    /** How fast sound goes through that air. */
    double sound() {
        return new Air(thick, new Spot(0, 0, 0)).sound();
    }

    /** How fast {@code strip} goes through the air. */
    Spot at(final Strip strip) {
        final Spot moved = goes.plus(spins.cross(strip.at()));
        return strip.washed() < 0 || strip.washed() >= washes.size() ? moved : moved.plus(new Spot(0, 0, washes.get(
                strip.washed())));
    }
}
