package melons.innocent.ropeways.machine;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

/**
 * Where something holds a line's rope up.
 *
 * @param far  how far along the line it stands
 * @param high how high over its foot the rope is there
 * @param foot its foot, on the land
 */
public record Tower(double far, double high, Spot foot) implements Scalar {
}
