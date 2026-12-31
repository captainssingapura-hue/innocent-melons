package melons.innocent.vehicles.mocks;

import melons.innocent.core.motion.Spot;

/**
 * Something a vehicle lets down, or up, about a hinge that lies across it: a ramp to drive up, or a door over that.
 *
 * @param at    where its hinge is, in metres from the vehicle's nought
 * @param opens how far it turns from shut to all the way open, in radians: what is behind its hinge going down, and
 *              what is ahead of it up
 */
public record Gate(Spot at, double opens) {
}
