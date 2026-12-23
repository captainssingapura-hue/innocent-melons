package melons.innocent.frame.axles;

import melons.innocent.extended.travel.Moved;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Springing;
import melons.innocent.extended.rear.Flange;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Corner;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.corner.Wheel;
import melons.innocent.extended.corner.WheelJoined;
import melons.innocent.frame.spec.LeafMounts;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Platform;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.wheels.Rim;
import melons.innocent.vehiclelab.wheels.RimDesign;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The light pickup's live rear axle on leaf springs, joined to its frame part to part: each spring bolted by its front
 * eye in its hanger and hung by its rear one in a shackle; the axle on the springs, held by U-bolts; the wheels' ends
 * on the axle's, the same as the independent axle's but for its links; and a damper each side. A rubber stop is
 * under each rail, over the axle, and a motor on each caliper for parking. It has no anti-roll bar, as light pickups
 * on leaf springs mostly have none.
 *
 * @param points its points
 */
record LeafRear(LeafPoints points) implements RearEnd {

    private static final int ROUND = 24;

    @Override
    public List<Connection> joined(final Platform frame) {
        final Shapes shapes = new Shapes(ROUND);
        final Part axle = new LiveAxle(points, shapes).part();
        final List<Connection> joined = new ArrayList<>(sprung(new InFrame(frame), shapes, axle));
        final Rim rim = RimDesign.SPOKED.rim(shapes);
        final Corner corner = points.end().corner(points, rim, shapes);
        final Part carrier = corner.carrier();
        joined.add(new Connection("rear axle, end", axle, "end, right", carrier, "hub", Joining.BOLTED));
        joined.addAll(new WheelJoined(corner, new Wheel(points.end().size(), points, shapes, rim), points.called())
                .to(carrier));
        joined.add(new ParkingBrake(points.end(), shapes).joined(joined.stream().map(Connection::carried)
                .filter(p -> p.name().equals("rear brake caliper")).findFirst().orElseThrow()));
        joined.add(new Connection(LeafMounts.STOP, new InFrame(frame).named("rear rail"), LeafMounts.STOP,
                new RailStop(points).part(), "rail", Joining.BOLTED));
        return joined;
    }

    /** The axle's own, which goes up and down with it and tips as the springs bend. */
    @Override
    public Flange flange(final double up) {
        return flange(up, up);
    }

    @Override
    public Flange flange(final double left, final double right) {
        final Flange standing = new LiveAxle(points, new Shapes(ROUND)).flange();
        final Moved axle = new LeafPosed(points).axle(left, right);
        return new Flange(axle.of(standing.at()), axle.turned(standing.way()));
    }

    @Override
    public Posture posed(final double left, final double right) {
        return new LeafPosed(points).at(left, right);
    }

    @Override
    public Vec3 wheel() {
        return points.wheel();
    }

    @Override
    public WheelSize size() {
        return points.end().size();
    }

    @Override
    public Springing springing(final double standing) {
        return new LeafSpringing(points, standing);
    }

    @Override
    public String driven() {
        return LiveAxle.NAME;
    }

    /** The springs from the frame, the axle on them, and the dampers. */
    private List<Connection> sprung(final InFrame frame, final Shapes shapes, final Part axle) {
        final Part spring = spring();
        final LeafHardware hardware = new LeafHardware(points, shapes);
        final Part shackle = hardware.shackle();
        final Part damper = new EyedDamper(points.damperFoot(), points.damperTop(), shapes).part("rear damper");
        return List.of(new Connection(spring.name() + ", front eye", frame.named(points.mounts().front().name()),
                        "bolt", spring, "front eye", Joining.BUSHED),
                new Connection(shackle.name() + ", pivot", frame.named(points.mounts().back().name()), "bolt", shackle,
                        "pivot", Joining.BUSHED),
                new Connection(spring.name() + ", rear eye", shackle, "eye", spring, "rear eye", Joining.BUSHED),
                new Connection("rear axle on its springs", spring, "pad", axle, "pad, right", Joining.BOLTED),
                new Connection("rear spring U-bolts", axle, "pad, right", hardware.bolts(), "pad", Joining.BOLTED),
                new Connection(damper.name() + ", foot", axle, "damper, right", damper, "foot", Joining.BUSHED),
                new Connection(damper.name() + ", top", frame.named(points.mounts().damper().name()), "bolt", damper,
                        "top", Joining.BUSHED));
    }

    private Part spring() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("front eye", points.frontEye());
        named.put("pad", points.seat());
        named.put("rear eye", points.rearEye());
        return new Making(new Made(Material.STEEL, false)).part("rear leaf spring", Group.SPRINGS, true, named,
                points.spring().mesh(points.standing()));
    }
}
