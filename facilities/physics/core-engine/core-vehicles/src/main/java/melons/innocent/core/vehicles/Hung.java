package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;

/**
 * What is hinged to one wing, where it hangs, in metres from the aircraft's own nought.
 *
 * @param hinge what it is
 * @param side  one, on the right or in the middle; less one, on the left
 * @param length which length it is on of a wing that bends; less than nothing, of one that does not or before that
 * @param at    the middle of the line it turns about
 * @param about that line's way, one long: turned to the right about it, it lifts more
 */
public record Hung(Hinge hinge, int side, int length, Spot at, Spot about) {
}
