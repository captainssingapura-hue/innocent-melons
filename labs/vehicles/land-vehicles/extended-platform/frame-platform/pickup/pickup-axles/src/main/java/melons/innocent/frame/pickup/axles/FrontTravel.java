package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Moved;

import java.util.List;

/**
 * How the front axle moves, on its right: its wheel up and down on the two wishbones, and turned by the rack. The
 * wishbones turn about their hinges, the carrier keeps its two balls as far apart as they are, and the tie rod keeps
 * its length; so where the rack and the wheel's height are said, everything else follows. The left is its mirror, its
 * rack the other way.
 *
 * @param points the axle's points
 */
public record FrontTravel(FrontPoints points) {

    private static final int STEPS = 40;
    private static final double NEAR = 1e-9;

    /**
     * How it stands.
     *
     * @param wheel  the carrier and all on it, the wheel too
     * @param lower  the lower wishbone
     * @param upper  the upper one
     * @param damper how long the damper is, from its foot to its top
     */
    public record Pose(Moved wheel, Moved lower, Moved upper, double damper) {

        /** How far the wheel leans in at its top, in degrees. */
        public double leaned() {
            return Math.toDegrees(Math.asin(wheel.right().y()));
        }

        /** How far it is turned to the right, in degrees. */
        public double turned() {
            return Math.toDegrees(Math.atan2(-wheel.right().z(), wheel.right().x()));
        }
    }

    /** With the wheel's middle {@code up} over where it stands, the rack {@code rack} to the right. */
    public Pose at(final double up, final double rack) {
        final double arm = points.lowerBall().x() - points.lowerHinge().getFirst().x();
        double turn = 0;
        for (int k = 0; k < STEPS; k++) {
            final double off = up - (posed(turn, rack).wheel().of(points.wheel()).y() - points.wheel().y());
            if (Math.abs(off) < NEAR) {
                return posed(turn, rack);
            }
            turn += off / arm * 0.8;
        }
        throw new IllegalArgumentException("the wheel does not get " + up + " up with the rack at " + rack);
    }

    /** With the lower wishbone turned {@code turn} up about its hinge. */
    private Pose posed(final double turn, final double rack) {
        final Hinge lower = hinge(points.lowerHinge());
        final Hinge upper = hinge(points.upperHinge());
        final Vec3 low = lower.turned(points.lowerBall(), turn);
        final Vec3 was = points.upperBall().minus(points.lowerBall());
        final double raised = upper.reaching(points.upperBall(), low, was.length())
                .orElseThrow(() -> new IllegalArgumentException("the wishbones do not go so far"));
        final Vec3 high = upper.turned(points.upperBall(), raised);
        final Moved leaning = leaning(was.unit(), high.minus(low).unit(), low);
        final Vec3 end = points.rackEnd();
        final double rod = points.tieRodOuter().minus(end).length();
        final Hinge pins = new Hinge(low, high.minus(low).unit());
        final double steered = pins.reaching(leaning.of(points.tieRodOuter()), end.plus(new Vec3(rack, 0, 0)), rod)
                .orElseThrow(() -> new IllegalArgumentException("the tie rod does not go so far"));
        final Moved arm = new Moved(p -> lower.turned(p, turn));
        return new Pose(new Moved(p -> pins.turned(leaning.of(p), steered)), arm,
                new Moved(p -> upper.turned(p, raised)),
                points.damperTop().minus(arm.of(points.damperFoot())).length());
    }

    /** The carrier taken from its lower ball to {@code low}, tipped the least that brings {@code from} to {@code to}. */
    private Moved leaning(final Vec3 from, final Vec3 to, final Vec3 low) {
        final Vec3 about = from.cross(to);
        if (about.length() < NEAR * NEAR) {
            return new Moved(p -> p.minus(points.lowerBall()).plus(low));
        }
        final Hinge tip = new Hinge(new Vec3(0, 0, 0), about.unit());
        final double angle = Math.atan2(about.length(), from.dot(to));
        return new Moved(p -> tip.turned(p.minus(points.lowerBall()), angle).plus(low));
    }

    /** From its rear bush to its front one, so that a turn about it lifts what is on the right of it. */
    private Hinge hinge(final List<Vec3> bushes) {
        return new Hinge(bushes.getLast(), bushes.getFirst().minus(bushes.getLast()).unit());
    }
}
