package melons.innocent.demos.roads.ride;

import melons.innocent.core.offroad.Drawing;

/**
 * What a vehicle draws.
 *
 * @param it      the one behind
 * @param drawing the two as the off-road engine goes by them, and how they are joined
 */
record Trailing(OnItsWheels it, Drawing drawing) {
}
