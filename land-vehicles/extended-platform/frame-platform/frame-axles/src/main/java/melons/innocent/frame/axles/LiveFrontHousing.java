package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.BallJoint;
import melons.innocent.vehiclelab.forms.Clevis;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A live front axle's housing, one piece from yoke to yoke: the case to the left, its cover ahead and its nose behind,
 * its pinion high; a tube out to each side, and at its end a yoke whose two arms hold the ball joints the wheel turns
 * on; and on the tubes the cups its coils stand on, the lugs its dampers and its radius arms are fixed to, the brackets
 * its anti-roll bar turns in, and on the right the Panhard rod's. The shafts and the gears in it are not drawn.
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
    /** How far its nose is tipped up toward the gearbox, in degrees. */
    private static final double TIPPED = 3;
    /** How far in from the lower ball joints the tubes end. */
    private static final double SHORT = 7;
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
        named.put("propeller shaft", flange().at());
        return CAST.part(NAME, Group.DRIVELINE, false, named, form()).as(new DriveParts.LiveAxle());
    }

    /** What the front propeller shaft is bolted to, standing. */
    Flange flange() {
        return new Flange(nose(housing().nose()), nose(housing().nose()).minus(nose(0)).unit());
    }

    private Housing housing() {
        return points.axle().housing();
    }

    private Mesh form() {
        final double big = housing().big();
        final Vec3 gears = points.gears();
        final List<Mesh> made = new ArrayList<>(List.of(
                shapes.drum(gears.minus(ACROSS.times(housing().side())), gears.plus(ACROSS.times(housing().side())),
                        housing().round()),
                shapes.drum(gears.plus(AHEAD.times(6)), gears.plus(AHEAD.times(14.5 * big)), 11 * big),
                shapes.drum(gears.plus(AHEAD.times(14.4 * big)), gears.plus(AHEAD.times(16 * big)), 8.5 * big),
                shapes.drum(nose(6), nose(19 * big), 7 * big),
                shapes.drum(nose(18.9 * big), nose(housing().nose() - 2), 4.6 * big),
                shapes.drum(nose(housing().nose() - 2.1), nose(housing().nose()), 5.4 * big), rodLug()));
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
        return List.of(shapes.drum(at(from, 0, 0), at(socket, 0, 0), housing().tube() + COLLAR),
                new Sleeve(at((socket + to) / 2, 0, 0), ACROSS, Math.abs(to - socket) + 0.2, housing().tube(),
                        housing().tube() - housing().wall(), ROUND).mesh(),
                shapes.drum(at(to - side * 1.5, 0, 0), at(to, 0, 0), housing().flange()));
    }

    /** The two arms at a tube's end, each out and round to its ball joint. */
    private List<Mesh> yoke(final int side) {
        final Swivel swivel = points.axle().swivel();
        final List<Mesh> made = new ArrayList<>();
        for (final int up : List.of(1, -1)) {
            final Vec3 right = up > 0 ? points.upperBall() : points.lowerBall();
            final Vec3 ball = side > 0 ? right : points.mirrored(right);
            made.add(shapes.pipe(List.of(at(side * (points.lowerBall().x() - SHORT - 1), up * 2.4, 0),
                    at(ball.x() - side * 1.4, up * (swivel.up() - 4.5), ball.z() / 2), ball), swivel.yoke()));
            made.add(new BallJoint(ball, new Vec3(0, up, 0), swivel.ball(), swivel.pinned() + 2.2, ROUND).mesh());
        }
        return made;
    }

    /** What a coil stands on, and what keeps it from moving off that. */
    private List<Mesh> cup(final int side) {
        final Vec3 seat = side > 0 ? points.seat() : points.mirrored(points.seat());
        final Vec3 up = new Vec3(0, 1, 0);
        final CoilSize coil = points.axle().coil();
        return List.of(shapes.drum(seat.minus(up.times(1.2)), seat, coil.cup()),
                shapes.box(new Vec3(seat.x(), points.middle().y() + (housing().perch() - 1) / 2, points.middle().z()),
                        housing().padWide(), housing().perch() - 1, housing().pad()),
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
        final Vec3 arm = at(pivot.x(), -1, (3 + to) / 2);
        return shapes.joined(List.of(shapes.box(arm, 5, 4, to - 3),
                new Clevis(pivot, new Vec3(pivot.x(), arm.y() + 1.9, pivot.z()), AHEAD, rod.wide() + 0.8, LUG_THICK,
                        rod.eye() + 0.2, BOLT, 5, ROUND).mesh()));
    }

    /** The place {@code along} back on its pinion's line, tipped about its middle. */
    private Vec3 nose(final double along) {
        final double tipped = Math.toRadians(TIPPED);
        return points.gears().plus(new Vec3(0, along * Math.sin(tipped) + housing().pinion() * Math.cos(tipped),
                housing().pinion() * Math.sin(tipped) - along * Math.cos(tipped)));
    }

    private Vec3 at(final double x, final double up, final double along) {
        return points.middle().plus(new Vec3(x, up, along));
    }

    private void both(final Map<String, Vec3> named, final String name, final Vec3 at) {
        named.put(name + ", right", at);
        named.put(name + ", left", points.mirrored(at));
    }
}
