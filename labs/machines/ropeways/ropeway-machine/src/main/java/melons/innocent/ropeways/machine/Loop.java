package melons.innocent.ropeways.machine;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.moving.Freedom;

/**
 * The rope's loop along a line: up the right-hand side as one faces up the line, half round the upper station's great
 * wheel, down the left, and half round the lower one's. It begins where the up side leaves the lower wheel.
 *
 * @param course the loop as a course that a carrier follows, closed
 * @param side   how long one side of it is, wheel to wheel, along the rope
 */
public record Loop(Freedom.Follows course, double side) implements Scalar {

    /** How far round the loop the up side ends at the upper wheel, and the down side at the lower: its stations. */
    public double[] wheels() {
        final double whole = course.length();
        final double round = whole / 2 - side;
        return new double[] {side + round / 2, whole - round / 2};
    }
}
