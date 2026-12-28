package melons.innocent.core.collision;

import melons.innocent.core.motion.Spot;

/**
 * How much room there is between a body as it stands and a solid.
 *
 * @param far  how far apart they are, at the least; less than nothing, how deep the one is in the other
 * @param spot the spot of the body that is nearest to the solid, in the world
 * @param out  which way is out of the solid there, one long
 */
record Room(double far, Spot spot, Spot out) {
}
