package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Corner;
import melons.innocent.extended.corner.Wheel;
import melons.innocent.extended.corner.WheelJoined;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.extended.travel.Springing;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.axles.EyedDamper;
import melons.innocent.frame.axles.FullFloat;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.pickup.spec.LeafMounts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.vehiclelab.wheels.Rim;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A pickup's live rear axle on leaf springs, joined to its frame part to part: each spring bolted by its front
 * eye in its hanger and hung by its rear one in a shackle; the axle on the springs, held by U-bolts; the wheels' ends
 * on the axle's, the same as the independent axle's but for its links; and a damper each side. A rubber stop is
 * under each rail, over the axle, and a motor on each caliper for parking. It has no anti-roll bar, as light pickups
 * on leaf springs mostly have none. In a heavy one are its gears and the shafts that turn its wheels.
 *
 * @param points its points
 */
record LeafRear(LeafPoints points) implements RearEnd {

    private static final int ROUND = 24;

    @Override
    public List<Connection> joined(final Platform frame) {
        final Part axle = axle();
        final List<Connection> joined = new ArrayList<>(sprung(new InFrame(frame), axle));
        joined.addAll(ends(axle));
        joined.add(new Connection(LeafMounts.STOP, new InFrame(frame).named("rear rail"), LeafMounts.STOP,
                new RailStop(points).part(), "rail", Joining.BOLTED));
        return joined;
    }

    /** Its housing. */
    Part axle() {
        return new LiveAxle(points, new Shapes(ROUND)).part();
    }

    /** How its parts are joined to {@code axle} with no frame over it. */
    List<Connection> alone(final Part axle) {
        final List<Connection> joined = new ArrayList<>(own(spring(), shackle(), damper(), axle));
        joined.addAll(ends(axle));
        return joined;
    }

    /** What is at the ends of {@code axle}. */
    private List<Connection> ends(final Part axle) {
        final Shapes shapes = new Shapes(ROUND);
        final List<Connection> joined = new ArrayList<>();
        final Rim rim = points.end().rim(shapes, points.drive().map(FullFloat::wheel).orElse(0.0));
        final Corner corner = points.end().corner(points, rim, shapes);
        final Part carrier = corner.carrier();
        joined.add(new Connection("rear axle, end", axle, "end, right", carrier, "hub", Joining.BOLTED));
        final List<Connection> wheel = new WheelJoined(corner, new Wheel(points.end().size(), points, shapes, rim),
                points.called()).to(carrier);
        joined.addAll(wheel);
        points.drive().ifPresent(drive -> joined.addAll(new FloatingShafts(points, drive, shapes)
                .joined(axle, wheel.getFirst().carried())));
        joined.add(new ParkingBrake(points.end(), shapes).joined(joined.stream().map(Connection::carried)
                .filter(p -> p.name().equals("rear brake caliper")).findFirst().orElseThrow()));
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

    /** Its gears and its shafts, if they are drawn. */
    @Override
    public List<Spinning> turning(final String shaft) {
        return points.drive().map(drive -> {
            final List<Spinning> all = new ArrayList<>(new AxleGears(points.geared(drive), new Shapes(ROUND))
                    .turning(shaft));
            all.addAll(points.end().turning(FloatingShafts.NAME, "rear wheel"));
            return all;
        }).orElseGet(List::of);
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
        return points.driven() ? points.called() + AxleGears.PINION : LiveAxle.NAME;
    }

    /** The springs from the frame, the axle on them, and the dampers. */
    private List<Connection> sprung(final InFrame frame, final Part axle) {
        final Part spring = spring();
        final Part shackle = shackle();
        final Part damper = damper();
        final List<Connection> joined = new ArrayList<>(List.of(
                new Connection(spring.name() + ", front eye", frame.named(points.mounts().front().name()), "bolt",
                        spring, "front eye", Joining.BUSHED),
                new Connection(shackle.name() + ", pivot", frame.named(points.mounts().back().name()), "bolt", shackle,
                        "pivot", Joining.BUSHED)));
        joined.addAll(own(spring, shackle, damper, axle));
        joined.add(new Connection(damper.name() + ", top", frame.named(points.mounts().damper().name()), "bolt",
                damper, "top", Joining.BUSHED));
        return joined;
    }

    /** How they are joined to each other, whatever holds them. */
    private List<Connection> own(final Part spring, final Part shackle, final Part damper, final Part axle) {
        return List.of(
                new Connection(spring.name() + ", rear eye", shackle, "eye", spring, "rear eye", Joining.BUSHED),
                new Connection("rear axle on its springs", spring, "pad", axle, "pad, right", Joining.BOLTED),
                new Connection("rear spring U-bolts", axle, "pad, right",
                        new LeafHardware(points, new Shapes(ROUND)).bolts(), "pad", Joining.BOLTED),
                new Connection(damper.name() + ", foot", axle, "damper, right", damper, "foot", Joining.BUSHED));
    }

    private Part shackle() {
        return new LeafHardware(points, new Shapes(ROUND)).shackle();
    }

    private Part damper() {
        return new EyedDamper(points.damperFoot(), points.damperTop(), points.axle().damper(), new Shapes(ROUND))
                .part("rear damper");
    }

    private Part spring() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("front eye", points.frontEye());
        named.put("pad", points.seat());
        named.put("rear eye", points.rearEye());
        return new Making(new Made(Material.STEEL, false)).part("rear leaf spring", Group.SPRINGS, true, named,
                points.spring().mesh(points.standing())).as(new AxleParts.LeafSpring());
    }
}
