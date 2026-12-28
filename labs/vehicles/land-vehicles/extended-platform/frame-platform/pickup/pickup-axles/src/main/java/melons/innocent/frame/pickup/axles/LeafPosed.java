package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.axles.EyedDamper;
import melons.innocent.frame.axles.LeafLeaning;
import melons.innocent.frame.axles.LeafTravel;
import melons.innocent.frame.pickup.spec.LeafMounts;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Posture.Placed;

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

    /** The left wheel {@code left} up from where it stands, and the right one {@code right}. */
    Posture at(final double left, final double right) {
        final LeafLeaning.Leaning leaning = leaning(left, right);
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

    private LeafLeaning.Leaning leaning(final double left, final double right) {
        return new LeafLeaning(points).at(left, right);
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
