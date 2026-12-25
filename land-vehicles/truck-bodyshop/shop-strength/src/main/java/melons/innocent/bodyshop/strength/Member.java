package melons.innocent.bodyshop.strength;

import melons.innocent.bodyshop.spec.Place;

import java.util.Optional;

/**
 * A straight run of a bar between two nodes; or what holds two bars' middle lines together at a joint, that does not
 * give.
 *
 * @param of     the bar it is of, or the joint
 * @param a      the node at its one end
 * @param b      and at the other
 * @param facing the way its section's width runs, as near as may be
 * @param walls  its section; none for what holds a joint
 */
record Member(String of, int a, int b, Place facing, Optional<Walls> walls) {
}
