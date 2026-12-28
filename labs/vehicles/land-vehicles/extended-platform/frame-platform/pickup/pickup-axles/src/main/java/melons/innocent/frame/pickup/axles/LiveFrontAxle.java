package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Corner;
import melons.innocent.extended.corner.Wheel;
import melons.innocent.extended.corner.WheelJoined;
import melons.innocent.extended.travel.Springing;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.axles.EyedDamper;
import melons.innocent.frame.axles.GearCase;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.pickup.spec.LiveMounts;
import melons.innocent.frame.pickup.spec.SpringTower;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.vehiclelab.wheels.Rim;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A heavy pickup's live front axle on coils, joined to its frame part to part: a coil each side between the axle and a
 * seat under its tower; a radius arm each side from the axle back to its hanger, and the Panhard rod across; a damper
 * behind each coil; the anti-roll bar on the axle, a link from each end of it up to the rail; the wheels' ends turning
 * on the axle's ball joints; and the steering gear inside the left rail, its arm, the drag link and the tie rod. A
 * rubber stop is under each rail, over the axle. In it are its gears and the shafts that turn its wheels.
 *
 * @param points its points
 */
record LiveFrontAxle(LiveFrontPoints points) implements FrontEnd {

    private static final int ROUND = 24;
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    @Override
    public List<Connection> joined(final Platform frame) {
        final Shapes shapes = new Shapes(ROUND);
        final InFrame in = new InFrame(frame);
        final Part axle = new LiveFrontHousing(points, shapes).part();
        final List<Connection> joined = new ArrayList<>(sprung(in, axle, shapes));
        joined.addAll(held(in, axle, shapes));
        joined.addAll(new LiveFrontBar(points).joined(in, axle));
        final Rim rim = points.end().rim(shapes, points.axle().drive().lock().wheel());
        final Corner corner = points.end().corner(points, rim, shapes);
        final Part carrier = corner.carrier();
        joined.add(new Connection("front lower ball joint", axle, "lower joint, right", carrier, "lower joint",
                Joining.BALL_JOINT));
        joined.add(new Connection("front upper ball joint", axle, "upper joint, right", carrier, "upper joint",
                Joining.BALL_JOINT));
        joined.addAll(steering(in, carrier, shapes));
        final List<Connection> wheel = new WheelJoined(corner, new Wheel(size(), points, shapes, rim),
                points.called()).to(carrier);
        joined.addAll(wheel);
        joined.addAll(new AxleShafts(points, shapes).joined(axle, wheel.getFirst().carried()));
        return joined;
    }

    /** The coils from their towers, the axle on them, its dampers and its stops. */
    private List<Connection> sprung(final InFrame frame, final Part axle, final Shapes shapes) {
        final LiveFrontSprings springs = new LiveFrontSprings(points, shapes);
        final Part seat = springs.seat();
        final Part coil = springs.coil();
        final Part damper = damper(points.damperFoot(), AHEAD);
        return List.of(new Connection(seat.name(), frame.named(SpringTower.NAME), "damper", seat, "tower",
                        Joining.BOLTED),
                new Connection(coil.name() + ", top", seat, "coil", coil, "top", Joining.SEATED),
                new Connection(coil.name() + ", foot", coil, "seat", axle, "coil, right", Joining.SEATED),
                new Connection(damper.name() + ", top", frame.named(points.mounts().damper().name()), "arm", damper,
                        "top", Joining.BUSHED),
                new Connection(damper.name() + ", foot", axle, "damper, right", damper, "foot", Joining.BUSHED),
                new Connection(LiveMounts.STOP, frame.named("front rail"), LiveMounts.STOP,
                        new RailStop(points).part(), "rail", Joining.BOLTED));
    }

    /** What keeps the axle in its place. */
    private List<Connection> held(final InFrame frame, final Part axle, final Shapes shapes) {
        final LiveFrontLinks links = new LiveFrontLinks(points, shapes);
        final Part arm = links.arm();
        final Part rod = links.rod();
        return List.of(new Connection(arm.name() + ", eye", frame.named(points.mounts().arm().name()), "bolt", arm,
                        "eye", Joining.BUSHED),
                new Connection(arm.name() + ", front", arm, "front", axle, "arm, front, right", Joining.BUSHED),
                new Connection(arm.name() + ", rear", arm, "rear", axle, "arm, rear, right", Joining.BUSHED),
                new Connection(rod.name() + ", frame", frame.named(points.mounts().rod().name()), "rod", rod, "frame",
                        Joining.BUSHED),
                new Connection(rod.name() + ", axle", rod, "axle", axle, "rod", Joining.BUSHED));
    }

    private List<Connection> steering(final InFrame frame, final Part carrier, final Shapes shapes) {
        final LiveFrontSteering by = new LiveFrontSteering(points, shapes);
        final Part gear = by.gear();
        final Part arm = by.arm();
        final Part drag = by.drag();
        final Part tie = by.tie();
        return List.of(new Connection(gear.name(), frame.named("front rail"), LiveMounts.GEAR, gear, "rail, right",
                        Joining.BOLTED),
                new Connection(arm.name(), gear, "shaft", arm, "shaft", Joining.BOLTED),
                new Connection(drag.name() + ", arm", arm, "ball", drag, "arm", Joining.BALL_JOINT),
                new Connection(drag.name() + ", tie rod", drag, "tie rod", tie, "drag link", Joining.BALL_JOINT),
                new Connection(tie.name(), tie, "end, right", carrier, "tie rod", Joining.BALL_JOINT));
    }

    /** A damper with its foot at {@code foot} and the bolt through that running {@code along}. */
    Part damper(final Vec3 foot, final Vec3 along) {
        return new EyedDamper(foot, points.damperTop(), points.axle().damper(), along, AHEAD, new Shapes(ROUND))
                .part("front damper");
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
        return new LiveFrontSpringing(points, standing);
    }

    @Override
    public Optional<Flange> flange(final double left, final double right) {
        final Flange standing = new GearCase(points.geared(), new Shapes(ROUND)).flange();
        final Moved axle = new LiveFrontTravel(points).axle(left, right);
        return Optional.of(new Flange(axle.of(standing.at()), axle.turned(standing.way())));
    }

    @Override
    public Posture posed(final double left, final double right) {
        return new LiveFrontPosed(points).at(left, right, 0);
    }

    /** Its gears, and what locks its hubs to their shafts. */
    @Override
    public List<Spinning> turning(final String shaft) {
        final List<Spinning> all = new ArrayList<>(new AxleGears(points.geared(), new Shapes(ROUND)).turning(shaft));
        all.addAll(points.end().turning(AxleShafts.LOCK, "front wheel"));
        return all;
    }

    @Override
    public Posture shafts(final double left, final double right, final double turnedLeft, final double turnedRight) {
        return new AxleShafts(points, new Shapes(ROUND)).posed(new LiveFrontTravel(points).at(left, right, 0),
                turnedLeft, turnedRight);
    }
}
