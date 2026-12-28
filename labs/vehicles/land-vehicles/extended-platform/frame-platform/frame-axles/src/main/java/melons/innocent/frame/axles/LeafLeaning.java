package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Moved;

/**
 * Where an axle on leaf springs has got to, leaning from its one wheel to its other. Each spring goes as its own seat
 * does; the axle is as far along and as much tipped as the two are between them, and turned as the one takes it further
 * along than the other.
 *
 * @param line the axle on its springs
 */
public record LeafLeaning(LeafLine line) {

    /** The axle, and how each side's spring lies. */
    public record Leaning(Moved axle, LeafTravel.Pose left, LeafTravel.Pose right) {
    }

    /** Its left wheel {@code left} up from where it stands, and its right one {@code right}. */
    public Leaning at(final double left, final double right) {
        final double mean = (left + right) / 2;
        final double lean = Math.asin((right - left) / 2 / line.wheel().x());
        final double lower = line.seat().x() * Math.sin(lean);
        final LeafTravel travel = new LeafTravel(line);
        final LeafTravel.Pose one = travel.at(mean + lower);
        final LeafTravel.Pose other = travel.at(mean - lower);
        final double along = along(one);
        final double alongOther = along(other);
        final double turned = Math.atan2(alongOther - along, 2 * line.seat().x());
        final Hinge across = new Hinge(line.middle(), new Vec3(1, 0, 0));
        final Hinge ahead = new Hinge(line.middle(), new Vec3(0, 0, 1));
        final Hinge up = new Hinge(line.middle(), new Vec3(0, 1, 0));
        final double tipped = Math.toRadians((one.tipped() + other.tipped()) / 2);
        final Vec3 on = new Vec3(0, mean, (along + alongOther) / 2);
        return new Leaning(new Moved(p -> up.turned(ahead.turned(across.turned(p, -tipped), lean), turned).plus(on)),
                other, one);
    }

    private double along(final LeafTravel.Pose pose) {
        return pose.axle().of(line.middle()).z() - line.middle().z();
    }
}
