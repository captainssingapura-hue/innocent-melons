package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.frame.axles.AxleDrive;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Clevis;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Posture.Placed;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What takes a live front axle's turning from its gears to its wheels, on each side: a shaft in the tube, the right one
 * the longer as the case is to the left; a joint whose middle is on the line its wheel is steered about, so that it
 * bends there and nothing slides; the stub shaft beyond, through the wheel's carrier into the hub; and the lock on the
 * hub's face that joins the two.
 *
 * <p>The shafts in the tubes are said of the axle and the rest of the wheels, so where a joint's cross is in both its
 * forks is not said by a connection.
 *
 * @param points the axle's points
 * @param shapes what they are shaped with
 */
record AxleShafts(LiveFrontPoints points, Shapes shapes) {

    /** What they are called. */
    static final String LONG = "long front axle shaft";
    static final String SHORT = "short front axle shaft";
    static final String JOINT = "front axle joint";
    static final String STUB = "front stub shaft";
    static final String LOCK = "front hub lock";
    private static final Making STEEL = new Making(new Made(Material.STEEL, true));
    private static final Making CAP = new Making(new Made(Material.ALUMINIUM, true));
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final int ROUND = 24;
    /** What a cap stands off the hole it is in, and the lock off the hub and the stub. */
    private static final double OFF = 0.05;
    /** And its cap off the stub's end. */
    private static final double CLEAR = 0.3;
    /** The lock's flange, how thick; and its dial, how far round and how far it stands out. */
    private static final double FLANGE = 0.9;
    private static final double DIAL = 2.4;
    private static final double DIAL_OUT = 0.9;

    private AxleDrive size() {
        return points.axle().drive();
    }

    /** The joint's middle on the right, or on the left. */
    private Vec3 joint(final int side) {
        return side > 0 ? points.joint() : points.mirrored(points.joint());
    }

    /** The shaft in one tube, its fork's ears over and under the joint. */
    Part inner(final int side) {
        final Vec3 out = ACROSS.times(side);
        final Vec3 from = points.gears().plus(out.times(size().shaft().inner()));
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("gears", from);
        named.put("joint", joint(side));
        final Vec3 foot = joint(side).minus(out.times(size().joint().reach()));
        return STEEL.part(side > 0 ? LONG : SHORT, Group.DRIVELINE, false, named, shapes.joined(List.of(
                shapes.drum(from, foot.plus(out.times(0.1)), size().shaft().round()), fork(side, foot, UP))))
                .as(new DriveParts.AxleShaft());
    }

    /** The joint's cross, a cap on each of its four ends. */
    Part cross() {
        final AxleDrive.Joint by = size().joint();
        final Vec3 at = joint(1);
        final double end = by.apart() / 2 + by.ear();
        final List<Mesh> made = new ArrayList<>(List.of(shapes.box(at, 2.6, 2.6, 2.6)));
        for (final Vec3 way : List.of(UP, UP.times(-1), AHEAD, AHEAD.times(-1))) {
            made.add(shapes.drum(at.plus(way.times(1.2)), at.plus(way.times(by.apart() / 2 - 0.6)), 1.2));
            made.add(shapes.drum(at.plus(way.times(by.apart() / 2 - 0.7)), at.plus(way.times(end)), by.cap()));
        }
        return STEEL.part(JOINT, Group.DRIVELINE, true, new LinkedHashMap<>(Map.of("middle", at)),
                shapes.joined(made)).as(new DriveParts.UniversalJoint());
    }

    /** The stub shaft, its fork's ears ahead of the joint and behind it. */
    Part stub() {
        final Vec3 at = joint(1);
        final Vec3 foot = at.plus(ACROSS.times(size().joint().reach()));
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("joint", at);
        named.put("hub", points.hub());
        named.put("lock", points.hubFace());
        return STEEL.part(STUB, Group.DRIVELINE, true, named, shapes.joined(List.of(fork(1, foot, AHEAD),
                shapes.drum(foot.minus(ACROSS.times(0.1)), at.plus(ACROSS.times(size().shaft().stub())),
                        size().shaft().round())))).as(new DriveParts.StubShaft());
    }

    /** What locks the hub to it. */
    Part lock() {
        final AxleDrive.Lock lock = size().lock();
        final Vec3 face = points.hubFace();
        final double deep = lock.bore().deep() - 0.1;
        final double hole = joint(1).x() + size().shaft().stub() - face.x() + CLEAR;
        final double splines = size().shaft().round() + OFF;
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("hub", face);
        return CAP.part(LOCK, Group.CARRIERS, true, named, shapes.joined(List.of(
                new Sleeve(out(-deep / 2), ACROSS, deep, lock.bore().seat() - OFF, splines, ROUND).mesh(),
                new Sleeve(out(FLANGE / 2), ACROSS, FLANGE, lock.flange(), splines, ROUND).mesh(),
                new Sleeve(out((FLANGE - 0.1 + hole) / 2), ACROSS, hole - FLANGE + 0.1, lock.cap(), splines, ROUND)
                        .mesh(),
                shapes.drum(out(hole - 0.05), out(lock.out() - DIAL_OUT), lock.cap()),
                shapes.drum(out(lock.out() - DIAL_OUT - 0.1), out(lock.out()), DIAL))))
                .as(new DriveParts.HubLock());
    }

    private Vec3 out(final double by) {
        return points.hubFace().plus(ACROSS.times(by));
    }

    /** A fork on one side's joint, its caps along {@code pin}. */
    private Mesh fork(final int side, final Vec3 foot, final Vec3 pin) {
        final AxleDrive.Joint by = size().joint();
        return new Clevis(joint(side), foot, pin, by.apart(), by.ear(), by.tip(), by.cap() + OFF, by.wide(), ROUND)
                .mesh();
    }

    /** How the ones in the tubes are joined to the {@code axle}, its gears and its wheels' {@code hub}. */
    List<Connection> joined(final Part axle, final Part hub) {
        final AxleGears gears = new AxleGears(points.geared(), shapes);
        final Part crown = gears.crown();
        final List<Connection> joined = new ArrayList<>(gears.joined(axle, gears.pinion(), crown));
        for (final int side : List.of(1, -1)) {
            final Part inner = inner(side);
            joined.add(new Connection(inner.name(), crown, gears.shaft(side), inner, "gears", Joining.SPLINED));
        }
        final Part stub = stub();
        final Part lock = lock();
        joined.add(new Connection(STUB, hub, "carrier", stub, "hub", Joining.HINGE));
        joined.add(new Connection(JOINT, stub, "joint", cross(), "middle", Joining.HINGE));
        joined.add(new Connection(LOCK, hub, "wheel", lock, "hub", Joining.BOLTED));
        joined.add(new Connection(LOCK + ", shaft", stub, "lock", lock, "hub", Joining.SPLINED));
        return joined;
    }

    /** Where they have got to, the axle in {@code pose} and the shafts in both its tubes turned {@code turn}. */
    Posture posed(final LiveFrontTravel.Pose pose, final double turn) {
        return posed(pose, turn, turn);
    }

    /**
     * The same, the shafts in its tubes turned {@code left} and {@code right} radians as the wheels roll ahead: the
     * cross goes round with the shaft in the tube and leans in its fork, and the stub shaft's fork is on the cross's
     * other two ends.
     */
    Posture posed(final LiveFrontTravel.Pose pose, final double left, final double right) {
        final Map<String, Placed> all = new LinkedHashMap<>();
        final Moved axle = pose.axle();
        for (final int side : List.of(1, -1)) {
            final double turn = side > 0 ? right : left;
            final Vec3 over = axle.up().times(Math.cos(turn)).plus(axle.ahead().times(Math.sin(turn)));
            final String said = side > 0 ? "right " : "left ";
            final Vec3 at = joint(side);
            final Vec3 out = (side > 0 ? pose.right() : pose.left()).right();
            final Vec3 along = out.cross(over).unit();
            all.put(side > 0 ? LONG : SHORT, new Placed(about(at, axle, axle.right(), over,
                    axle.right().cross(over))));
            all.put(said + JOINT, new Placed(about(at, axle, over.cross(along), over, along)));
            all.put(said + STUB, new Placed(about(at, axle, out, along.cross(out), along)));
        }
        return new Posture(all);
    }

    /** What was across, up and ahead now those ways, about {@code at}, gone where the {@code axle} takes that. */
    private Moved about(final Vec3 at, final Moved axle, final Vec3 right, final Vec3 up, final Vec3 ahead) {
        final Moved turned = new Moved(new Vec3(0, 0, 0), right, up, ahead);
        return new Moved(axle.of(at).minus(turned.of(at)), right, up, ahead);
    }
}
