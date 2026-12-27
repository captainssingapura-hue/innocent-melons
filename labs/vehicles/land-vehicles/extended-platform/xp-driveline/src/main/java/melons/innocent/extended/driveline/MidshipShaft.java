package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The first of two shafts to an axle too far off for one: a universal joint bolted to what drives it, a tube, and its
 * back turning in a bearing held in rubber under a crossmember, a flange behind that for the next shaft. It never
 * slides: the next one does.
 *
 * @param from   what it is driven by
 * @param held   the middle of its bearing
 * @param size   how big it is
 * @param shapes what it is shaped with
 */
public record MidshipShaft(Flange from, Vec3 held, MidshipSize size, Shapes shapes) {

    /** The points its parts are joined by. */
    public static final String FROM = "driven by";
    public static final String DRIVES = "drives";
    public static final String BEARING = "bearing";
    public static final String OVER = "crossmember";
    private static final Made STEEL = new Made(Material.STEEL, false);
    private static final double GAP = 0.02;
    /** How long the cone is that its tube is closed by at each end, and how thick its last flange is. */
    private static final double CONE = 4.2;
    private static final double FLANGE = 2.1;
    /** How far round what is left at a cone's middle is. */
    private static final double CORE = 0.5;
    /** How far out its hanger's plate reaches past its ring. */
    private static final double FOOT = 5;

    /** The shaft, called {@code name}. */
    public Part part(final String name) {
        return new Making(STEEL).part(name, Group.DRIVELINE, false, named(new Point(FROM, from.at()),
                new Point(BEARING, held), new Point(DRIVES, to().at())), mesh(0)).as(new DriveParts.MidshipShaft());
    }

    /** Its form, turned {@code turn} radians as a screw going from what drives it is. */
    public Mesh mesh(final double turn) {
        final Joints by = joints();
        final double yoke = size.joint().yoke();
        final double tube = size.tube().round();
        final Vec3 joint = by.at(from);
        final Vec3 way = way();
        final Vec3 first = by.turned(new Vec3(1, 0, 0), from.way(), turn);
        final Vec3 pin = way.cross(first).unit();
        final double ends = held.minus(joint).length() - size.before();
        final double last = size.before() + size.behind();
        return shapes.joined(List.of(by.plate(from), by.yoke(joint, from.way().times(-1), first),
                by.yoke(joint, way, pin), by.spider(joint, first), by.spider(joint, pin),
                new Lathed(joint, way, List.of(new Spot(yoke - 0.1, CORE), new Spot(yoke - 0.1,
                        size.joint().tip() + 1.5), new Spot(yoke + CONE, tube), new Spot(yoke + CONE, CORE)), 24)
                        .mesh(),
                by.sleeve(joint.plus(way.times(yoke + CONE - 0.1)), joint.plus(way.times(ends)), tube,
                        tube - size.tube().wall()),
                new Lathed(joint.plus(way.times(ends)), way, List.of(new Spot(-0.1, CORE), new Spot(-0.1, tube),
                        new Spot(size.before() - size.half() - 1, size.shaft() + 0.8),
                        new Spot(size.before() - size.half() - GAP, size.shaft() + 0.8),
                        new Spot(size.before() - size.half() - GAP, size.shaft() - GAP),
                        new Spot(last - FLANGE, size.shaft() - GAP), new Spot(last - FLANGE, size.joint().plate()),
                        new Spot(last, size.joint().plate()), new Spot(last, CORE)), 24).mesh()));
    }

    /** What the next shaft is bolted to. */
    public Flange to() {
        return new Flange(held.plus(way().times(size.behind())), way());
    }

    /** How far its joint bends, in degrees. */
    public double bent() {
        return joints().angle(way(), from.way());
    }

    /** How many turns a minute it would whirl at. */
    public double whirls() {
        return size.tube().whirls(held.minus(joints().at(from)).length());
    }

    /** What its back turns in, called {@code name}. */
    public Part bearing(final String name) {
        return new Making(STEEL).part(name, Group.DRIVELINE, false, named(new Point(BEARING, held)),
                ring(size.half(), size.bearing(), size.shaft())).as(new DriveParts.MidshipBearing());
    }

    /** The rubber round that. */
    public Part cushion(final String name) {
        return new Making(new Made(Material.RUBBER, true)).part(name, Group.DRIVELINE, false,
                named(new Point(BEARING, held)), ring(size.half() + 0.6, size.rubber(), size.bearing() + GAP))
                .as(new DriveParts.BearingCushion());
    }

    /** What holds that under a crossmember whose underside is {@code over} so high. */
    public Part hanger(final String name, final double over) {
        final double outer = size.rubber() + GAP + size.wall();
        final double along = 2 * size.half() + 2;
        final double top = over - GAP;
        final double wide = 2 * (outer + FOOT);
        final double leg = top - size.wall() / 2 - held.y();
        final Vec3 across = new Vec3(outer - size.wall() / 2, 0, 0);
        final Vec3 mid = held.plus(new Vec3(0, leg / 2, 0));
        final Mesh form = shapes.joined(List.of(ring(size.half() + 1, outer, size.rubber() + GAP),
                shapes.box(mid.plus(across), size.wall(), leg, along),
                shapes.box(mid.minus(across), size.wall(), leg, along),
                shapes.box(new Vec3(held.x(), top - size.wall() / 2, held.z()), wide, size.wall(), along),
                head(outer + FOOT / 2, top), head(-outer - FOOT / 2, top)));
        return new Making(STEEL).part(name, Group.DRIVELINE, false, named(new Point(OVER, new Vec3(held.x(), over,
                held.z())), new Point(BEARING, held)), form).as(new DriveParts.BearingHanger());
    }

    /** A bolt's head under its plate, so far {@code out}. */
    private Mesh head(final double out, final double top) {
        final Vec3 at = held.plus(new Vec3(out, top - size.wall() - held.y(), 0));
        return new Shapes(6).drum(at, at.minus(new Vec3(0, 1, 0)), 1.4);
    }

    private Mesh ring(final double half, final double outer, final double inner) {
        return joints().sleeve(held.minus(way().times(half)), held.plus(way().times(half)), outer, inner);
    }

    /** The way it runs, from its joint. */
    private Vec3 way() {
        return held.minus(joints().at(from)).unit();
    }

    private Joints joints() {
        return new Joints(size.joint(), shapes);
    }

    private Map<String, Vec3> named(final Point... said) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        for (final Point point : said) {
            named.put(point.name(), point.at());
        }
        return named;
    }
}
