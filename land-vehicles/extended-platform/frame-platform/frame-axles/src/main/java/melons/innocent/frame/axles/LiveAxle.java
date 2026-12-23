package melons.innocent.frame.axles;

import melons.innocent.extended.rear.Flange;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Clevis;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A live axle's housing, one piece from wheel to wheel: the case round its crown wheel, a cover behind and its nose
 * ahead, with the flange the propeller shaft is bolted to; a tube out to each side, a flange at its end for what the
 * wheel turns in; and on each tube the pad its spring stands on and the lug its damper is hinged in. The shafts and
 * the gears in it are not drawn. Every size chosen, about a light pickup's.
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
    /** The case: how round, and how far out its sides are and the tubes' sockets. */
    private static final double CASE = 13;
    private static final double SIDE = 8;
    private static final double SOCKET = 15;
    /** How far under its middle its pinion is, and how far ahead its flange. */
    private static final double PINION = 3.8;
    private static final double NOSE = 32;
    /** How far its nose is tipped up toward the gearbox, in degrees, so its shaft bends alike at both ends. */
    private static final double TIPPED = 3;
    /** The tubes' walls, and how far in from the hub they end. */
    private static final double WALL = 0.8;
    private static final double SHORT = 4.55;
    /** The springs' pads, how long and how wide. */
    private static final double PAD = 14;
    private static final double PAD_WIDE = 7.6;
    /** The dampers' lugs: how far apart their cheeks are, and how thick. */
    private static final double LUG = 4.8;
    private static final double LUG_THICK = 0.8;

    /** It. */
    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("middle", points.middle());
        both(named, "end", points.hub());
        both(named, "pad", points.seat());
        both(named, "damper", points.damperFoot());
        named.put("propeller shaft", flange().at());
        return CAST.part(NAME, Group.DRIVELINE, false, named, form());
    }

    /** What the propeller shaft is bolted to, standing. */
    Flange flange() {
        return new Flange(nose(NOSE), nose(NOSE).minus(nose(0)).unit());
    }

    private Mesh form() {
        final List<Mesh> made = new ArrayList<>(List.of(
                shapes.drum(at(-SIDE, 0, 0), at(SIDE, 0, 0), CASE),
                shapes.drum(at(0, 0, -14.5), at(0, 0, -6), 11),
                shapes.drum(at(0, 0, -16), at(0, 0, -14.4), 8.5),
                shapes.drum(nose(6), nose(19), 7),
                shapes.drum(nose(18.9), nose(NOSE - 2), 4.6),
                shapes.drum(nose(NOSE - 2.1), nose(NOSE), 5.4)));
        for (final int side : List.of(1, -1)) {
            final double end = points.hub().x() - SHORT;
            made.add(shapes.drum(at(side * (SIDE - 0.1), 0, 0), at(side * SOCKET, 0, 0), 6.5));
            made.add(tube(side * (SOCKET - 0.1), side * end, LeafPoints.TUBE));
            made.add(tube(side * (end - 1.2), side * end, 5.8));
            made.add(shapes.box(new Vec3(side * points.seat().x(), points.middle().y() + (LeafPoints.PERCH + 2) / 2,
                    points.middle().z()), PAD_WIDE, LeafPoints.PERCH - 2, PAD));
            made.add(lug(side));
        }
        return shapes.joined(made);
    }

    private Mesh tube(final double from, final double to, final double round) {
        return new Sleeve(at((from + to) / 2, 0, 0), ACROSS, Math.abs(to - from), round, LeafPoints.TUBE - WALL, ROUND)
                .mesh();
    }

    private Mesh lug(final int side) {
        final Vec3 foot = points.damperFoot();
        final Vec3 pivot = new Vec3(side * foot.x(), foot.y(), foot.z());
        final Vec3 tube = new Vec3(pivot.x(), points.middle().y(), points.middle().z());
        return new Clevis(pivot, tube.plus(pivot.minus(tube).unit().times(LeafPoints.TUBE - 0.4)), ACROSS, LUG,
                LUG_THICK, 2.2, 0.75, 6, ROUND).mesh();
    }

    /** The place {@code along} ahead on its pinion's line, tipped about its middle. */
    private Vec3 nose(final double along) {
        final double tipped = Math.toRadians(TIPPED);
        return at(0, along * Math.sin(tipped) - PINION * Math.cos(tipped),
                PINION * Math.sin(tipped) + along * Math.cos(tipped));
    }

    private Vec3 at(final double x, final double up, final double along) {
        return points.middle().plus(new Vec3(x, up, along));
    }

    private void both(final Map<String, Vec3> named, final String name, final Vec3 at) {
        named.put(name + ", right", at);
        named.put(name + ", left", new Vec3(-at.x(), at.y(), at.z()));
    }
}
