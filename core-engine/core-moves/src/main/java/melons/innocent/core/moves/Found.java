package melons.innocent.core.moves;

import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Walkable;

/**
 * A surface with what it says at a spot.
 *
 * @param on      the surface, which says who provides it
 * @param footing how high it is there, how it grips and which way it faces
 */
public record Found(Walkable on, Footing footing) {

    /** How high it is there. */
    public double high() {
        return footing.high();
    }
}
