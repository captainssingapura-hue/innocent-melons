package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.extended.travel.Moved;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Posture.Placed;
import melons.innocent.frame.spec.LeafMounts;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Where every part of the live rear axle has got to, its wheels up or down: the axle leaning from the one to the other
 * with all that is on it, and each side's spring bent, its shackle swung and its damper drawn out as far as its own
 * side asks. How the springs twist as it leans is not drawn.
 *
 * @param points the axle's points
 */
record LeafPosed(LeafPoints points) {

    private static final int ROUND = 24;
    private static final String RIGHT = "right ";
    private static final List<String> CARRIED = List.of("rear spring U-bolts", "rear wheel carrier", "rear hub",
            "rear brake shield", "rear brake disc", "rear brake caliper", ParkingBrake.NAME, "rear wheel", "rear tyre");

    /** The axle, and how each side's spring lies. */
    private record Leaning(Moved axle, LeafTravel.Pose left, LeafTravel.Pose right) {
    }

    /** The left wheel {@code left} up from where it stands, and the right one {@code right}. */
    Posture at(final double left, final double right) {
        final Leaning leaning = leaning(left, right);
        final Map<String, Placed> all = new LinkedHashMap<>();
        all.put(LiveAxle.NAME, new Placed(leaning.axle()));
        final List<String> ends = new ArrayList<>(CARRIED);
        if (points.driven()) {
            all.put(points.called() + AxleGears.PINION, new Placed(leaning.axle()));
            all.put(points.called() + AxleGears.CROWN, new Placed(leaning.axle()));
            ends.add(FloatingShafts.NAME);
        }
        for (final String name : ends) {
            all.put(RIGHT + name, new Placed(leaning.axle()));
            all.put("left " + name, new Placed(leaning.axle()));
        }
        return new Posture(all).with(side(leaning.right(), leaning.axle()))
                .with(side(leaning.left(), leaning.axle().mirrored()).mirrored());
    }

    /** The axle, leaning from its one wheel to its other. */
    Moved axle(final double left, final double right) {
        return leaning(left, right).axle();
    }

    /**
     * Each spring goes as its own seat does; the axle is as far along and as much tipped as the two are between them,
     * and turned as the one takes it further along than the other.
     */
    private Leaning leaning(final double left, final double right) {
        final double mean = (left + right) / 2;
        final double lean = Math.asin((right - left) / 2 / points.wheel().x());
        final double lower = points.seat().x() * Math.sin(lean);
        final LeafTravel travel = new LeafTravel(points);
        final LeafTravel.Pose one = travel.at(mean + lower);
        final LeafTravel.Pose other = travel.at(mean - lower);
        final double along = along(one);
        final double alongOther = along(other);
        final double turned = Math.atan2(alongOther - along, 2 * points.seat().x());
        final Hinge across = new Hinge(points.middle(), new Vec3(1, 0, 0));
        final Hinge ahead = new Hinge(points.middle(), new Vec3(0, 0, 1));
        final Hinge up = new Hinge(points.middle(), new Vec3(0, 1, 0));
        final double tipped = Math.toRadians((one.tipped() + other.tipped()) / 2);
        final Vec3 on = new Vec3(0, mean, (along + alongOther) / 2);
        return new Leaning(new Moved(p -> up.turned(ahead.turned(across.turned(p, -tipped), lean), turned).plus(on)),
                other, one);
    }

    private double along(final LeafTravel.Pose pose) {
        return pose.axle().of(points.middle()).z() - points.middle().z();
    }

    /** What is between the axle and the frame, on the right. */
    private Posture side(final LeafTravel.Pose pose, final Moved axle) {
        final Shapes shapes = new Shapes(ROUND);
        final Map<String, Placed> all = new LinkedHashMap<>();
        all.put(RIGHT + "rear leaf spring", new Placed(points.spring().mesh(pose.spring())));
        all.put(RIGHT + "rear spring shackle", new Placed(pose.shackle()));
        final RailStop stop = new RailStop(points);
        all.put(RIGHT + LeafMounts.STOP, new Placed(stop.with(axle.of(new Vec3(stop.top().x(), points.middle().y(),
                points.middle().z())).y())));
        final Vec3 foot = axle.of(points.damperFoot());
        all.put(RIGHT + "rear damper", new Placed(Optional.of(new EyedDamper(foot, points.damperTop(),
                points.axle().damper(), shapes).part("rear damper").form()), new Moved(p -> p.plus(foot))));
        return new Posture(all);
    }
}
