package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Pose;

/**
 * An end of a section: a cut straight across a road, and all that another section needs to know to go on from it with
 * no step and no kink. It is told the way its traffic goes, and along its left edge. It lies in one plane there, so
 * how high it is, and how steep, is known all the way across.
 *
 * @param at    where its left edge is, how high that is and which way the road heads
 * @param slope how the road rises there, along that edge
 * @param fall  how it falls across, to the right
 * @param bend  how sharply it bends, along that edge, to the right
 * @param lanes what lies across it
 */
public record End(Pose at, Grade slope, Crossfall fall, Curvature bend, Lanes lanes) implements Scalar {

    private static final double PERCENT = 100;
    private static final double BACK = 180;

    /** How high the plane it lies in is at a place on the map: near it, how high the road is. */
    public double height(final double x, final double z) {
        final double way = StrictMath.toRadians(at.heading());
        final double dx = x - at.x();
        final double dz = z - at.z();
        final double along = dx * StrictMath.sin(way) + dz * StrictMath.cos(way);
        final double across = dx * StrictMath.cos(way) - dz * StrictMath.sin(way);
        return at.up() + (along * slope.percent() - across * fall.percent()) / PERCENT;
    }

    /** Where {@code across} from its left edge is, how high that is, and which way the road heads. */
    public Pose across(final double across) {
        final double way = StrictMath.toRadians(at.heading());
        return new Pose(at.x() + across * StrictMath.cos(way), at.z() - across * StrictMath.sin(way),
                at.up() - across * fall.percent() / PERCENT, at.heading());
    }

    /**
     * The same road there told along a line {@code across} from its left edge: in a bend that line is shorter or longer
     * than the edge, and so bends otherwise, and rises as much over another length.
     */
    public End along(final double across) {
        final double shorter = 1 - bend.value() * across;
        return new End(across(across), new Grade(slope.percent() / shorter), fall, new Curvature(bend.value()
                / shorter), lanes);
    }

    /** The same, as whoever goes the other way comes to it. */
    public End reversed() {
        final End right = along(lanes.width());
        return new End(new Pose(right.at.x(), right.at.z(), right.at.up(), right.at.heading() + BACK), new Grade(
                -right.slope.percent()), new Crossfall(-fall.percent()), new Curvature(-right.bend.value()),
                lanes.reversed());
    }
}
