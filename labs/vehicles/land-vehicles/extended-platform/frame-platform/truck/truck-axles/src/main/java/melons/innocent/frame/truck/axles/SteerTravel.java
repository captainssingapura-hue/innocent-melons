package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Solved;
import melons.innocent.extended.travel.Swung;
import melons.innocent.frame.axles.LeafLeaning;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Moved;

/**
 * How a truck's front axle moves: up and down and leaning on its leaf springs, which hold it in its place too; and how
 * its wheels turn on it about their king pins, the steering gear's arm pushing the left one through the drag link and
 * the tie rod taking the right one with it.
 *
 * @param points the axle's points
 */
record SteerTravel(SteerPoints points) {

    /** The turns looked for are taken as this much more, to weigh as much as the lengths. */
    private static final double OVER = 100;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);

    /**
     * How it stands.
     *
     * @param springs the axle, and all that is fixed to it, and how each spring lies
     * @param right   what turns with the right wheel
     * @param left    what turns with the left one
     * @param tie     the tie rod
     * @param drag    the drag link
     * @param pitman  the steering gear's arm
     */
    record Pose(LeafLeaning.Leaning springs, Moved right, Moved left, Moved tie, Moved drag, Moved pitman) {

        /** How far its right wheel is turned to the right, in degrees. */
        double turnedRight() {
            return turned(right);
        }

        /** How far its left one is. */
        double turnedLeft() {
            return turned(left);
        }

        private double turned(final Moved wheel) {
            return Math.toDegrees(Math.atan2(wheel.ahead().x(), wheel.ahead().z()));
        }
    }

    /**
     * With its left wheel {@code left} up from where it stands, its right {@code right}, and the steering gear's arm
     * swung {@code steered} radians from straight down, back as it is more.
     */
    Pose at(final double left, final double right, final double steered) {
        final LeafLeaning.Leaning springs = new LeafLeaning(points).at(left, right);
        final Hinge shaft = new Hinge(points.shaft(), ACROSS);
        final Moved pitman = new Moved(p -> shaft.turned(p, steered));
        final double[] found = new Solved(q -> off(springs.axle(), pitman, q)).from(new double[] {0, 0});
        final Moved one = turned(found[0] / OVER, 1).then(springs.axle());
        final Moved other = turned(found[1] / OVER, -1).then(springs.axle());
        final Vec3 end = points.mirrored(points.tie());
        return new Pose(springs, one, other,
                new Swung(end, points.tie(), other.of(end), one.of(points.tie())).moved(),
                new Swung(points.pitman(), points.arm(), pitman.of(points.pitman()), other.of(points.arm())).moved(),
                pitman);
    }

    /** How much too long the tie rod and the drag link would be. */
    private double[] off(final Moved axle, final Moved pitman, final double[] q) {
        final Moved one = turned(q[0] / OVER, 1).then(axle);
        final Moved other = turned(q[1] / OVER, -1).then(axle);
        return new double[] {
                one.of(points.tie()).minus(other.of(points.mirrored(points.tie()))).length() - 2 * points.tie().x(),
                other.of(points.arm()).minus(pitman.of(points.pitman())).length()
                        - points.arm().minus(points.pitman()).length()};
    }

    /** What is on the king pin of one {@code side}, turned {@code angle} on it, to the right as it is more. */
    private Moved turned(final double angle, final int side) {
        final Hinge pin = side > 0 ? new Hinge(points.pin(), points.upright())
                : new Hinge(points.mirrored(points.pin()), points.mirrored(points.upright()));
        return new Moved(p -> pin.turned(p, angle));
    }
}
