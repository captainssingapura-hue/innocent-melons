package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Pose;

/**
 * A place along a road where it is too near another, and how it lies and goes there.
 *
 * @param road  the road, by name
 * @param s     how far along it
 * @param at    its line there
 * @param left  how far to the left of that its edge is
 * @param right how far to the right
 */
record Place(String road, double s, Pose at, double left, double right) implements Scalar {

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
     * their right, and lie over each other like that if they do, unless one is plainly on the left.
     */
    boolean left(final Place other) {
        final double[] edges = edges(other);
        final double off = (edges[0] + edges[1] - right + left) / 2;
        return against(other) ? off > -(left + right) / 2 : off > 0;
    }

    private double alike(final Place other) {
        return StrictMath.cos(Math.toRadians(at.heading() - other.at.heading()));
    }
}
