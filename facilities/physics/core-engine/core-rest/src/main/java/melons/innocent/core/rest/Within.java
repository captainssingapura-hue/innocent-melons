package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;

/**
 * A spot that is within a thing, as the thing itself says it: how far in, and which way is out. In the thing's
 * own frame.
 *
 * @param deep how far in the spot is, the shortest way out, in centimetres
 * @param out  which way is out from there, one long
 */
public record Within(double deep, Spot out) {
}
