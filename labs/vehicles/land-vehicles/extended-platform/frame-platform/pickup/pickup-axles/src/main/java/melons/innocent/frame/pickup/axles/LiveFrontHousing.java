package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.axles.DamperSize;
import melons.innocent.frame.axles.GearCase;
import melons.innocent.frame.axles.Housing;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.BallJoint;
import melons.innocent.parts.forms.Clevis;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A live front axle's housing, one piece from yoke to yoke: the case to the left, its cover ahead and its nose behind,
 * its pinion high; a tube out to each side, and at its end a yoke whose two arms reach round the shaft's joint to the
 * ball joints the wheel turns on; and on the tubes the cups its coils stand on, the lugs its dampers and its radius
 * arms are fixed to, the brackets its anti-roll bar turns in, and on the right the Panhard rod's. It is hollow, for its
 * gears ({@link AxleGears}) and its shafts ({@link AxleShafts}).
 *
 * @param points the axle's points
 * @param shapes what it is shaped with
 */
record LiveFrontHousing(LiveFrontPoints points, Shapes shapes) {

    /** What it is called. */
    static final String NAME = "front axle";
    private static final Making CAST = new Making(new Made(Material.IRON, false));
    private static final int ROUND = 24;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    /** How much further round the tubes' sockets are than the tubes. */
    private static final double COLLAR = 2.3;
    /** How far in from the lower ball joints the tubes end. */
    private static final double SHORT = 7;
    /** The legs the yokes' arms stand on: how thick, how wide, and how far from the middle they begin. */
    private static final double LEG = 2;
    private static final double LEG_WIDE = 5;
    private static final double LOW = 4;
    /** How thick its lugs' cheeks are, and how far round their holes. */
    private static final double LUG_THICK = 0.8;
    private static final double BOLT = 0.9;

    /** It. */
    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("middle", points.middle());
        both(named, "lower joint", points.lowerBall());
        both(named, "upper joint", points.upperBall());
        both(named, "coil", points.seat());
        both(named, "damper", points.damperFoot());
        both(named, "arm, front", points.arm(1));
        both(named, "arm, rear", points.arm(-1));
        named.put("rod", points.rod());
        named.put(LiveFrontBar.HELD, new LiveFrontBar(points).held());
        named.put(AxleGears.MIDDLE, points.gears());
        named.put(AxleGears.HELD, new GearCase(points.geared(), shapes).held());
        return CAST.part(NAME, Group.DRIVELINE, false, named, form()).as(new DriveParts.LiveAxle());
    }

    private Housing housing() {
        return points.axle().housing();
    }

    private Mesh form() {
        final List<Mesh> made = new ArrayList<>(new GearCase(points.geared(), shapes).forms());
        made.add(rodLug());
        made.addAll(new LiveFrontBar(points).brackets());
        for (final int side : List.of(1, -1)) {
            made.addAll(tube(side));
            made.addAll(yoke(side));
            made.addAll(cup(side));
            made.addAll(damperLug(side));
            made.add(armLug(side, 1));
            made.add(armLug(side, -1));
        }
        return shapes.joined(made);
    }

    private List<Mesh> tube(final int side) {
        final double from = -points.axle().aside() + side * (housing().side() - 0.1);
        final double socket = -points.axle().aside() + side * housing().socket();
        final double to = side * (points.lowerBall().x() - SHORT);
        final double inside = housing().tube() - housing().wall();
        return List.of(sleeve(from, socket, housing().tube() + COLLAR, inside),
                sleeve(socket - side * 0.1, to - side * 0.1, housing().tube(), inside),
                sleeve(to - side * 1.5, to, housing().flange(), points.axle().drive().shaft().sealed()));
    }

    private Mesh sleeve(final double from, final double to, final double outer, final double inner) {
        return new Sleeve(at((from + to) / 2, 0, 0), ACROSS, Math.abs(to - from), outer, inner, ROUND).mesh();
    }

    /** The two arms at a tube's end, each up from its flange and out over the shaft's joint to its ball. */
    private List<Mesh> yoke(final int side) {
        final Swivel swivel = points.axle().swivel();
        final double end = points.lowerBall().x() - SHORT;
        final List<Mesh> made = new ArrayList<>();
        for (final int up : List.of(1, -1)) {
            final Vec3 right = up > 0 ? points.upperBall() : points.lowerBall();
            final Vec3 ball = side > 0 ? right : points.mirrored(right);
            final double over = swivel.up() - 0.6;
            made.add(shapes.box(at(side * (end - LEG / 2), up * (over + LOW) / 2, 0), LEG, over - LOW, LEG_WIDE));
            made.add(shapes.pipe(List.of(at(side * (end - LEG / 2), up * over, 0),
                    at(side * (end + 2.8), up * (swivel.up() - 0.2), ball.z() / 2), ball), swivel.yoke()));
            made.add(new BallJoint(ball, new Vec3(0, up, 0), swivel.ball(), swivel.pinned() + 2.2, ROUND).mesh());
        }
        return made;
    }

    /** What a coil stands on, astride the tube, and what keeps it from moving off that. */
    private List<Mesh> cup(final int side) {
        final Vec3 seat = side > 0 ? points.seat() : points.mirrored(points.seat());
        final Vec3 up = new Vec3(0, 1, 0);
        final CoilSize coil = points.axle().coil();
        final double bore = housing().tube() - housing().wall();
        final double cheek = housing().pad() / 2 - bore;
        final double top = housing().perch() - 1;
        return List.of(shapes.drum(seat.minus(up.times(1.2)), seat, coil.cup()),
                shapes.box(at(seat.x(), (bore + top) / 2, 0), housing().padWide(), top - bore, 2 * bore),
                shapes.box(at(seat.x(), top / 2, bore + cheek / 2), housing().padWide(), top, cheek),
                shapes.box(at(seat.x(), top / 2, -bore - cheek / 2), housing().padWide(), top, cheek),
                shapes.drum(seat.minus(up.times(0.1)), seat.plus(up.times(2.5)), coil.reach() - coil.wire() - 0.3));
    }

    /** A shelf back from the tube with the damper's lug standing on it. */
    private List<Mesh> damperLug(final int side) {
        final Vec3 right = points.damperFoot();
        final Vec3 foot = side > 0 ? right : points.mirrored(right);
        final DamperSize damper = points.axle().damper();
        final double back = foot.z() - housing().lug() / 2 - LUG_THICK;
        final Vec3 shelf = new Vec3(foot.x(), points.middle().y() - 4.4, (back - 2) / 2);
        return List.of(shapes.box(shelf, 6, 2.4, -2 - back),
                new Clevis(foot, new Vec3(foot.x(), shelf.y() + 1.1, foot.z()), AHEAD, housing().lug(), LUG_THICK,
                        damper.eye() + 0.3, damper.bolt() + 0.05, 6, ROUND).mesh());
    }

    /** One of the two lugs a radius arm is bolted in, ahead of the tube or behind it. */
    private Mesh armLug(final int side, final int ahead) {
        final Vec3 right = points.arm(ahead);
        final Vec3 pivot = side > 0 ? right : points.mirrored(right);
        final Vec3 tube = at(pivot.x(), 0, 0);
        return new Clevis(pivot, tube.plus(pivot.minus(tube).unit().times(housing().tube() - 0.4)), ACROSS,
                points.axle().arm().wide() + 0.4, LUG_THICK, points.axle().arm().eye() + 0.1, BOLT, 6, ROUND).mesh();
    }

    /** The Panhard rod's, on an arm ahead from the right tube. */
    private Mesh rodLug() {
        final RodSize rod = points.axle().rod();
        final Vec3 pivot = points.rod();
        final double to = pivot.z() + rod.wide() / 2 + 0.4 + LUG_THICK;
        final Vec3 arm = at(pivot.x(), 0.3, (3.6 + to) / 2);
        return shapes.joined(List.of(shapes.box(arm, 5, 2.2, to - 3.6),
                new Clevis(pivot, new Vec3(pivot.x(), arm.y() + 0.6, pivot.z()), AHEAD, rod.wide() + 0.8, LUG_THICK,
                        rod.eye() + 0.2, BOLT, 5, ROUND).mesh()));
    }

    private Vec3 at(final double x, final double up, final double along) {
        return points.middle().plus(new Vec3(x, up, along));
    }

    private void both(final Map<String, Vec3> named, final String name, final Vec3 at) {
        named.put(name + ", right", at);
        named.put(name + ", left", points.mirrored(at));
    }
}
