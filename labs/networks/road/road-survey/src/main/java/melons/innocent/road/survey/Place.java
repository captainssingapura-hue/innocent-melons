package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

/**
 * A place along a road where it is too near another, and how it lies and goes there.
 *
 * @param road  the road, by name
 * @param s     how far along it
 * @param at    its line there
 * @param left  how far to the left of that its edge is
 * @param right how far to the right
 * @param keeps which side traffic keeps to there
 */
record Place(String road, double s, Pose at, double left, double right, Side keeps) implements Scalar {

    /** How far to the right of its line the edges of {@code other} are: its left edge, and its right. */
    double[] edges(final Place other) {
        final double heading = Math.toRadians(at.heading());
        final double middle = (other.at.x() - at.x()) * StrictMath.cos(heading) - (other.at.z() - at.z())
                * StrictMath.sin(heading);
        final double alike = alike(other);
        return new double[] {middle - other.left * alike, middle + other.right * alike};
    }

    /** Whether {@code other} goes the opposite way. */
    boolean against(final Place other) {
        return alike(other) < 0;
    }

    /**
     * Whether it is to the left of {@code other}, and to go further so. Two that go opposite ways have each other on
     * the side that traffic does not keep to, and lie over each other like that if they do, unless one is plainly on
     * the other.
     */
    boolean left(final Place other) {
        final double[] edges = edges(other);
        final double off = (edges[0] + edges[1] - right + left) / 2;
        final double half = (left + right) / 2;
        return off > (against(other) ? keeps == Side.LEFT ? -half : half : 0);
    }

    private double alike(final Place other) {
        return StrictMath.cos(Math.toRadians(at.heading() - other.at.heading()));
    }
}
