package melons.innocent.core.free;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;

/**
 * A place where the bodywork would come to something in a tick, in metres: a spot of it, and the plane it is kept
 * before.
 *
 * @param what  what it would come to
 * @param own   the spot of the bodywork, from the vehicle's middle of mass, in the vehicle's own ways
 * @param out   which way is out of that, one long, in the world
 * @param plane how far that way it reaches: the spot is clear of it as long as it is further that way
 */
public record Met(Path what, Spot own, Spot out, double plane) {

    /** How alike two ways out are to be one. */
    private static final double ALIKE = 0.99;

    /** Whether it is the same spot come to the same side of the same thing. */
    public boolean same(final Met other) {
        return own.equals(other.own) && what.equals(other.what) && out.dot(other.out) > ALIKE;
    }
}
