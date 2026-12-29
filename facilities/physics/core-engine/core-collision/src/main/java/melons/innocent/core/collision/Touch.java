package melons.innocent.core.collision;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;

/**
 * A place where a body would touch a solid on its way: a spot of the body, and the plane of the solid it is to be kept
 * before. Many may be found of one tick, so whatever rests on a thing or leans along one is held at each end of that.
 *
 * @param what  the solid
 * @param own   the spot of the body, in the body's frame
 * @param out   which way is out of the solid there, one long, in the world
 * @param plane how far that way the solid comes: the spot is clear of it as long as it is further that way
 */
public record Touch(Path what, Spot own, Spot out, double plane) {

    /** How alike two ways out are to be one. */
    private static final double ALIKE = 0.99;

    /** Whether it is the same place touching the same side as {@code other}, however far the two have come. */
    public boolean same(final Touch other) {
        return what.equals(other.what) && own.equals(other.own) && out.dot(other.out) > ALIKE;
    }
}
