package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Solved;
import melons.innocent.extended.travel.Tipped;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Moved;

/**
 * How one side of a live axle on leaf springs moves, up and down: the spring's front eye stays in its hanger and its
 * rear one swings on the shackle, its longest leaf stays as long as it is, and it bends as much ahead of the axle as
 * behind. The axle goes with the middle of it, a little ahead or behind and a little tipped. The bushes' own give is
 * left out, and so is the axle's twisting of the springs when it drives or brakes.
 *
 * @param points the axle on its springs
 */
public record LeafTravel(LeafLine points) {

    /** One of the figures looked for is how far the spring turns over this much of it. */
    private static final double OVER = 100;
    private static final double STEP = 1;

    /**
     * How it stands.
     *
     * @param axle    the axle, and all that is fixed to it
     * @param spring  how the spring lies
     * @param shackle the shackle
     * @param damper  how long the damper is
     */
    public record Pose(Moved axle, Bent spring, Moved shackle, double damper) {

        /** How far the axle is tipped, its nose up, in degrees. */
        public double tipped() {
            return Math.toDegrees(spring.pitch());
        }
    }

    /** With the axle's middle {@code up} over where it stands. */
    public Pose at(final double up) {
        final double ahead = points.ahead();
        final double behind = points.behind();
        final double[] found = followed(ahead, behind, up);
        final Moved axle = axle(found, up);
        final Bent bent = bent(found, up);
        return new Pose(axle, bent, new Tipped(points.pivot(), points.rearEye(), bent.place(-behind, 0)).moved(),
                points.damperTop().minus(axle.of(points.damperFoot())).length());
    }

    /** Followed there a little at a time from where it stands, so that its shackle does not turn over on the way. */
    private double[] followed(final double ahead, final double behind, final double up) {
        final int steps = Math.max(1, (int) Math.ceil(Math.abs(up) / STEP));
        double[] found = {points.standing().curve() * OVER, 0, 0};
        for (int k = 1; k <= steps; k++) {
            final double so = up * k / steps;
            found = new Solved(q -> off(ahead, behind, q, so)).from(found);
        }
        return found;
    }

    /** How far its front eye is from its hanger, up and along, and how much too long its shackle would be. */
    private double[] off(final double ahead, final double behind, final double[] q, final double up) {
        final Bent bent = bent(q, up);
        final Vec3 front = bent.place(ahead, 0).minus(points.frontEye());
        final double shackle = points.pivot().minus(points.rearEye()).length();
        return new double[] {front.y(), front.z(),
                points.pivot().minus(bent.place(-behind, 0)).length() - shackle};
    }

    private Bent bent(final double[] q, final double up) {
        final Bent was = points.standing();
        return new Bent(axle(q, up).of(was.middle()), q[1], q[0] / OVER, was.clamped());
    }

    private Moved axle(final double[] q, final double up) {
        final Hinge across = new Hinge(points.middle(), new Vec3(1, 0, 0));
        final Vec3 on = new Vec3(0, up, q[2]);
        return new Moved(p -> across.turned(p, -q[1]).plus(on));
    }
}
