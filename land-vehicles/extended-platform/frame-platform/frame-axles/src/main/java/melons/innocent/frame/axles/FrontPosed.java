package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Moved;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Posture.Placed;
import melons.innocent.extended.travel.Swung;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Where every part of the front axle has got to, its wheels up or down and straight ahead: what is on the carrier with
 * it, the wishbones about their hinges, the dampers and their coils as long as they are now, and the anti-roll bar
 * twisted between its links.
 *
 * @param points the axle's points
 */
record FrontPosed(FrontPoints points) {

    private static final int ROUND = 24;
    private static final String SIDE = "right front ";
    /** What goes with the wheel. */
    private static final List<String> CARRIED = List.of("wheel carrier", "hub", "brake shield", "brake disc",
            "brake caliper", "wheel", "tyre");

    /** The left wheel {@code left} up from where it stands, and the right one {@code right}. */
    Posture at(final double left, final double right) {
        final FrontTravel travel = new FrontTravel(points);
        final FrontTravel.Pose one = travel.at(right, 0);
        final FrontTravel.Pose other = travel.at(left, 0);
        final AntiRollBar bar = new AntiRollBar(points);
        return side(one).with(side(other).mirrored()).with(new Posture(Map.of("front anti-roll bar",
                new Placed(bar.twisted(other.lower(), one.lower())))));
    }

    /** The right side, standing so. */
    private Posture side(final FrontTravel.Pose pose) {
        final Map<String, Placed> all = new LinkedHashMap<>();
        CARRIED.forEach(name -> all.put(SIDE + name, new Placed(pose.wheel())));
        all.put(SIDE + "lower wishbone", new Placed(pose.lower()));
        all.put(SIDE + "damper bolt", new Placed(pose.lower()));
        all.put(SIDE + "upper wishbone", new Placed(pose.upper()));
        all.put(SIDE + "tie rod", new Placed(new Swung(points.rackEnd(), points.tieRodOuter(), points.rackEnd(),
                pose.wheel().of(points.tieRodOuter())).moved()));
        all.put(SIDE + "anti-roll bar link", new Placed(new AntiRollBar(points).linked(pose.lower())));
        final Vec3 foot = pose.lower().of(points.damperFoot());
        final CoilOver over = new CoilOver(points, new Shapes(ROUND));
        all.put(SIDE + "damper", new Placed(over.damper(foot)));
        all.put(SIDE + "bump stop", new Placed(over.stop(foot)));
        all.put(SIDE + "coil spring", new Placed(coil(over, foot)));
        return new Posture(all);
    }

    private Moved coil(final CoilOver over, final Vec3 foot) {
        final CoilOver.Ends was = over.ends(points.damperFoot());
        final CoilOver.Ends now = over.ends(foot);
        return new Swung(was.seat(), was.top(), now.seat(), now.top()).stretched();
    }
}
