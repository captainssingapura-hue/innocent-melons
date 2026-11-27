package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;

/**
 * A thing's surface under a spot, as the thing itself says it from its own shape: where the way down from the
 * spot first meets its outside, which way it faces there, how far it goes on before it ends, and how far under
 * the spot it is. In the thing's own frame. Only what moves on a thing asks it this.
 *
 * @param at     where the surface is under the spot
 * @param faces  which way it faces there, one long
 * @param within how far it goes on from there before its nearest edge, in centimetres
 * @param below  how far under the spot it is, the way down goes; less than nothing, a little over it
 */
public record Topped(Spot at, Spot faces, double within, double below) {
}
