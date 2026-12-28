package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;

/**
 * A surface near a spot, in metres.
 *
 * @param far how far off it is, straight: less than nothing, where the spot is under it
 * @param out the way from it to the spot, or out of it, one long
 */
public record Near(double far, Spot out) {
}
