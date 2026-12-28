package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Swung;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.pickup.spec.LiveMounts;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Posture.Placed;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Where every part of a live front axle has got to, its wheels up or down and turned or not.
 *
 * @param points the axle's points
 */
record LiveFrontPosed(LiveFrontPoints points) {

    private static final int ROUND = 24;
    private static final List<String> TURNING = List.of("front wheel carrier", "front hub", "front brake shield",
            "front brake disc", "front brake caliper", "front wheel", "front tyre", AxleShafts.LOCK);

    /**
     * The left wheel {@code left} up from where it stands, the right one {@code right}, the steering gear's arm turned
     * {@code steered} radians.
     */
    Posture at(final double left, final double right, final double steered) {
        final LiveFrontTravel.Pose pose = new LiveFrontTravel(points).at(left, right, steered);
        final Map<String, Placed> all = new LinkedHashMap<>();
        List.of(LiveFrontHousing.NAME, points.called() + AxleGears.PINION, points.called() + AxleGears.CROWN)
                .forEach(name -> all.put(name, new Placed(pose.axle())));
        all.put("front Panhard rod", new Placed(new LiveFrontLinks(points, new Shapes(ROUND))
                .between(pose.axle().of(points.rod()), pose.axle().ahead())));
        all.put("front tie rod", new Placed(pose.tie()));
        all.put("drag link", new Placed(pose.drag()));
        all.put("pitman arm", new Placed(pose.pitman()));
        final LiveFrontBar bar = new LiveFrontBar(points);
        all.put("front anti-roll bar", new Placed(Optional.of(bar.twisted(pose.axle())), pose.axle()));
        all.put("front anti-roll bar rubbers", new Placed(pose.axle()));
        TURNING.forEach(name -> {
            all.put("right " + name, new Placed(pose.right()));
            all.put("left " + name, new Placed(pose.left()));
        });
        return new Posture(all).with(new AxleShafts(points, new Shapes(ROUND)).posed(pose, 0))
                .with(side(pose.axle())).with(side(pose.axle().mirrored()).mirrored());
    }

    /** What is between the axle and the frame, on the right. */
    private Posture side(final Moved axle) {
        final Map<String, Placed> all = new LinkedHashMap<>();
        all.put("right front radius arm", new Placed(arm(axle)));
        all.put("right front coil spring", new Placed(new LiveFrontSprings(points, new Shapes(ROUND))
                .between(axle.of(points.seat()), axle.up())));
        all.put("right front anti-roll bar link", new Placed(new LiveFrontBar(points).linked(axle)));
        final RailStop stop = new RailStop(points);
        all.put("right " + LiveMounts.STOP, new Placed(stop.with(axle.of(new Vec3(stop.top().x(),
                points.middle().y(), points.middle().z())).y())));
        final Vec3 foot = axle.of(points.damperFoot());
        all.put("right front damper", new Placed(Optional.of(new LiveFrontAxle(points).damper(foot,
                axle.ahead()).form()),
                new Moved(p -> p.plus(foot))));
        return new Posture(all);
    }

    /** A radius arm goes and leans with the axle it is fixed to, but that its eye stays in its hanger. */
    private Moved arm(final Moved axle) {
        final Vec3 fixed = axle.of(points.arm(0));
        return axle.then(new Swung(fixed, axle.of(points.armEye()), fixed, points.armEye()).moved());
    }
}
