package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.rear.FinalDrive;
import melons.innocent.extended.rear.RearSpring;
import melons.innocent.extended.rear.RearSprings;
import melons.innocent.extended.travel.FiveLinkTravel;
import melons.innocent.extended.travel.Moved;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Posture.Placed;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Where every part of the independent rear axle has got to, its wheels up or down: what is on the carrier with it, each
 * link about its bush, and the springs, the dampers, their stops and the half shafts as long as they are now.
 *
 * @param points the axle's points
 * @param spring which spring it stands on
 */
record IndependentPosed(IndependentPoints points, RearSpring spring) {

    private static final int ROUND = 24;
    private static final String SIDE = "right ";
    private static final List<String> CARRIED = List.of("rear wheel carrier", "rear hub", "rear brake shield",
            "rear brake disc", "rear brake caliper", ParkingBrake.NAME, "rear wheel", "rear tyre");

    /** The left wheel {@code left} up from where it stands, and the right one {@code right}. */
    Posture at(final double left, final double right) {
        final FiveLinkTravel travel = new FiveLinkTravel(points);
        return side(travel.at(right)).with(side(travel.at(left)).mirrored());
    }

    /** The right side, standing so. */
    private Posture side(final FiveLinkTravel.Pose pose) {
        final Shapes shapes = new Shapes(ROUND);
        final Map<String, Placed> all = new LinkedHashMap<>();
        CARRIED.forEach(name -> all.put(SIDE + name, new Placed(pose.wheel())));
        pose.links().forEach((name, moved) -> all.put(SIDE + "rear " + name, new Placed(moved)));
        final Moved carrying = pose.links().get("spring link");
        all.put(SIDE + "rear spring link ball joint", new Placed(carrying));
        final RearSprings springs = new RearSprings(points, spring, shapes);
        all.put(SIDE + "rear " + spring.called(), sprung(springs, carrying));
        final Vec3 foot = carrying.of(points.damperFoot());
        all.put(SIDE + "rear damper", new Placed(springs.damper(foot)));
        all.put(SIDE + DamperStop.NAME, new Placed(new DamperStop(points, springs).with(foot)));
        all.put(SIDE + "rear half shaft", new Placed(new FinalDrive(points, points.run(), shapes).halfShaft()
                .to(pose.wheel().of(points.hub()), pose.wheel().right())));
        return new Posture(all);
    }

    /** The spring between its seat on the link and its top on the frame. */
    private Placed sprung(final RearSprings springs, final Moved carrying) {
        final Vec3 seat = carrying.of(points.springSeat());
        return new Placed(spring.between(seat, carrying.turned(springs.square()), points.springTop(),
                springs.shapes()));
    }
}
