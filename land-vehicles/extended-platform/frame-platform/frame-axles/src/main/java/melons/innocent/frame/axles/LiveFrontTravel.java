package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.extended.travel.Moved;
import melons.innocent.extended.travel.Solved;
import melons.innocent.extended.travel.Swung;
import melons.innocent.vehiclelab.forms.Shapes;

/**
 * How a live front axle moves: up and down and leaning, held along by its two radius arms and across by its Panhard
 * rod; and how its wheels turn on it, by the steering gear's arm through the drag link and the tie rod. The arms are
 * fixed to the axle at two places each, so it tips as it rises, about their rear eyes. As it leans the two arms would
 * tip it differently: their bushes give, and it goes midway.
 *
 * @param points the axle's points
 */
record LiveFrontTravel(LiveFrontPoints points) {

    /** The turns looked for are taken as this much more, to weigh as much as the lengths. */
    private static final double OVER = 100;
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /**
     * How it stands.
     *
     * @param axle   the axle, and all that is fixed to it
     * @param right  what turns with the right wheel
     * @param left   what turns with the left one
     * @param tie    the tie rod
     * @param drag   the drag link
     * @param pitman the steering gear's arm
     */
    record Pose(Moved axle, Moved right, Moved left, Moved tie, Moved drag, Moved pitman) {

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
     * turned {@code steered} radians from straight ahead.
     */
    Pose at(final double left, final double right, final double steered) {
        final Moved axle = axle(left, right);
        final Moved pitman = pitman(steered);
        final double[] found = new Solved(q -> off(axle, pitman, q)).from(new double[] {0, 0});
        final Moved one = turned(found[0] / OVER, 1).then(axle);
        final Moved other = turned(found[1] / OVER, -1).then(axle);
        final Moved tie = tie(one, other);
        return new Pose(axle, one, other, tie, new Swung(points.pitman(), points.drag(), pitman.of(points.pitman()),
                tie.of(points.drag())).moved(), pitman);
    }

    /** The axle alone. */
    Moved axle(final double left, final double right) {
        final double lean = Math.asin((right - left) / 2 / points.wheel().x());
        final double[] from = {0, (left + right) / 2, 0, 0, lean * OVER, 0};
        return placed(new Solved(q -> held(placed(q), left, right)).from(from));
    }

    /** The arm turned about its shaft. */
    private Moved pitman(final double steered) {
        final Hinge shaft = new Hinge(new LiveFrontSteering(points, new Shapes(3)).shaft(), UP);
        return new Moved(p -> shaft.turned(p, steered));
    }

    /** How far off each thing that holds the axle is, and each wheel from as high as it is asked to be. */
    private double[] held(final Moved axle, final double left, final double right) {
        final Vec3 wheel = points.wheel();
        final Vec3 eye = points.armEye();
        final Vec3 one = axle.of(eye).minus(eye);
        final Vec3 other = axle.of(points.mirrored(eye)).minus(points.mirrored(eye));
        return new double[] {axle.of(wheel).y() - wheel.y() - right,
                axle.of(points.mirrored(wheel)).y() - wheel.y() - left, one.z(), other.z(), one.y() + other.y(),
                axle.of(points.rod()).minus(points.rodEye()).length()
                        - points.rod().minus(points.rodEye()).length()};
    }

    /** Moved right, up and ahead, and then tipped, leaning and turned, by {@code q}. */
    private Moved placed(final double[] q) {
        final Hinge across = new Hinge(points.middle(), new Vec3(1, 0, 0));
        final Hinge ahead = new Hinge(points.middle(), new Vec3(0, 0, 1));
        final Hinge up = new Hinge(points.middle(), UP);
        final Vec3 on = new Vec3(q[0], q[1], q[2]);
        return new Moved(p -> up.turned(ahead.turned(across.turned(p, q[3] / OVER), q[4] / OVER), q[5] / OVER)
                .plus(on));
    }

    /** How much too long the tie rod and the drag link would be. */
    private double[] off(final Moved axle, final Moved pitman, final double[] q) {
        final Moved one = turned(q[0] / OVER, 1).then(axle);
        final Moved other = turned(q[1] / OVER, -1).then(axle);
        final Vec3 right = one.of(points.tie());
        final Vec3 left = other.of(points.mirrored(points.tie()));
        return new double[] {right.minus(left).length() - 2 * points.tie().x(),
                tie(one, other).of(points.drag()).minus(pitman.of(points.pitman())).length()
                        - points.drag().minus(points.pitman()).length()};
    }

    private Moved tie(final Moved right, final Moved left) {
        final Vec3 end = points.mirrored(points.tie());
        return new Swung(end, points.tie(), left.of(end), right.of(points.tie())).moved();
    }

    /** What is on the ball joints of one {@code side}, turned {@code angle} on them, to the right as it is more. */
    private Moved turned(final double angle, final int side) {
        final Vec3 lower = side > 0 ? points.lowerBall() : points.mirrored(points.lowerBall());
        final Vec3 upper = side > 0 ? points.upperBall() : points.mirrored(points.upperBall());
        final Hinge pin = new Hinge(lower, upper.minus(lower).unit());
        return new Moved(p -> pin.turned(p, angle));
    }
}
