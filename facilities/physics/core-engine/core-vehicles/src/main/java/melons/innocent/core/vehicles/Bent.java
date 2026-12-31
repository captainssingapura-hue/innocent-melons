package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;

/**
 * One length of a wing that bends, where it is joined to what is before it, in metres from the aircraft's own nought.
 *
 * @param side   one, on the right; less one, on the left
 * @param length which it is, from nought
 * @param at     where it is joined
 */
public record Bent(int side, int length, Spot at) {
}
