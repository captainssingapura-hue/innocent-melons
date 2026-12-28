package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.axles.DamperSize;
import melons.innocent.frame.axles.GearCase;
import melons.innocent.frame.axles.Housing;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Clevis;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A live axle's housing, one piece from wheel to wheel: the case round its crown wheel, a cover behind and its nose
 * ahead, with the flange the propeller shaft is bolted to; a tube out to each side, a flange at its end for what the
 * wheel turns in; and on each tube the pad its spring stands on and the lug its damper is hinged in. Where its gears
 * and its shafts are drawn ({@link FloatingShafts}) it is hollow for them; else its case is solid.
 *
 * @param points the axle's points
 * @param shapes what it is shaped with
 */
record LiveAxle(LeafPoints points, Shapes shapes) {

    /** What it is called. */
    static final String NAME = "rear axle";
    private static final Making CAST = new Making(new Made(Material.IRON, false));
    private static final int ROUND = 24;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    /** How much further round the tubes' sockets are than the tubes. */
    private static final double COLLAR = 2.3;
    /** How far in from the hub the tubes end. */
    private static final double SHORT = 4.55;
    /** How thick the cheeks of the dampers' lugs are. */
    private static final double LUG_THICK = 0.8;

    /** It. */
    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("middle", points.middle());
        both(named, "end", points.hub());
        both(named, "pad", points.seat());
        both(named, "damper", points.damperFoot());
        points.drive().ifPresentOrElse(drive -> {
            named.put(AxleGears.MIDDLE, points.middle());
            named.put(AxleGears.HELD, new GearCase(points.geared(drive), shapes).held());
        }, () -> named.put("propeller shaft", flange().at()));
        return CAST.part(NAME, Group.DRIVELINE, false, named, form()).as(new DriveParts.LiveAxle());
    }

    /** What the propeller shaft is bolted to, standing. */
    Flange flange() {
        return new Flange(nose(housing().nose()), nose(housing().nose()).minus(nose(0)).unit());
    }

    private Housing housing() {
        return points.axle().housing();
    }

    /** Its case with nothing in it, its nose and all. */
    private List<Mesh> solid() {
        final double big = housing().big();
        return List.of(shapes.drum(at(-housing().side(), 0, 0), at(housing().side(), 0, 0), housing().round()),
                shapes.drum(at(0, 0, -14.5 * big), at(0, 0, -6), 11 * big),
                shapes.drum(at(0, 0, -16 * big), at(0, 0, -14.4 * big), 8.5 * big),
                shapes.drum(nose(6), nose(19 * big), 7 * big),
                shapes.drum(nose(18.9 * big), nose(housing().nose() - 2), 4.6 * big),
                shapes.drum(nose(housing().nose() - 2.1), nose(housing().nose()), 5.4 * big));
    }

    private Mesh form() {
        final boolean hollow = points.driven();
        final List<Mesh> made = new ArrayList<>(points.drive()
                .map(drive -> new GearCase(points.geared(drive), shapes).forms()).orElseGet(this::solid));
        for (final int side : List.of(1, -1)) {
            final double end = points.hub().x() - SHORT;
            final double in = side * (housing().side() - 0.1);
            final double socket = side * housing().socket();
            made.add(hollow ? tube(in, socket, housing().tube() + COLLAR)
                    : shapes.drum(at(in, 0, 0), at(socket, 0, 0), housing().tube() + COLLAR));
            made.add(tube(side * (housing().socket() - 0.1), side * end, housing().tube()));
            made.add(tube(side * (end - 1.2), side * end, housing().flange()));
            made.addAll(hollow ? astride(side) : List.of(pad(side, 2, housing().pad(), 0)));
            made.add(lug(side));
        }
        return shapes.joined(made);
    }

    /** What a spring stands on, over a hollow tube and down each side of it. */
    private List<Mesh> astride(final int side) {
        final double bore = housing().tube() - housing().wall();
        final double cheek = housing().pad() / 2 - bore;
        return List.of(pad(side, bore, 2 * bore, 0), pad(side, 2, cheek, bore + cheek / 2),
                pad(side, 2, cheek, -bore - cheek / 2));
    }

    /** A block {@code low} over the axle's middle up to where the spring stands. */
    private Mesh pad(final int side, final double low, final double length, final double along) {
        return shapes.box(at(side * points.seat().x(), (housing().perch() + low) / 2, along), housing().padWide(),
                housing().perch() - low, length);
    }

    private Mesh tube(final double from, final double to, final double round) {
        return new Sleeve(at((from + to) / 2, 0, 0), ACROSS, Math.abs(to - from), round,
                housing().tube() - housing().wall(), ROUND).mesh();
    }

    private Mesh lug(final int side) {
        final DamperSize damper = points.axle().damper();
        final Vec3 foot = points.damperFoot();
        final Vec3 pivot = new Vec3(side * foot.x(), foot.y(), foot.z());
        final Vec3 tube = new Vec3(pivot.x(), points.middle().y(), points.middle().z());
        return new Clevis(pivot, tube.plus(pivot.minus(tube).unit().times(housing().tube() - 0.4)), ACROSS,
                housing().lug(), LUG_THICK, Math.max(2.2, damper.eye() + 0.3), damper.bolt() + 0.05, 6, ROUND).mesh();
    }

    /** The place {@code along} ahead on its pinion's line, tipped about its middle. */
    private Vec3 nose(final double along) {
        final double tipped = Math.toRadians(housing().tipped());
        return at(0, along * Math.sin(tipped) - housing().pinion() * Math.cos(tipped),
                housing().pinion() * Math.sin(tipped) + along * Math.cos(tipped));
    }

    private Vec3 at(final double x, final double up, final double along) {
        return points.middle().plus(new Vec3(x, up, along));
    }

    private void both(final Map<String, Vec3> named, final String name, final Vec3 at) {
        named.put(name + ", right", at);
        named.put(name + ", left", new Vec3(-at.x(), at.y(), at.z()));
    }
}
