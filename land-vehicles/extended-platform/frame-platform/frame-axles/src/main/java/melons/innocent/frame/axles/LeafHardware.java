package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What holds a leaf spring and swings it, on the right: the two bolts bent to a U over it and down round the axle's
 * tube to a plate under that, their nuts under the plate; and the shackle, two plates with a bush between them where it
 * hangs from the frame and the spring's rear eye between them below.
 *
 * @param points the axle's points
 * @param shapes what it is shaped with
 */
record LeafHardware(LeafPoints points, Shapes shapes) {

    private static final Making MADE = new Making(new Made(Material.STEEL, false));
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    /** The U-bolts: how round; how far ahead of the axle's middle and behind they are; the plate's thickness. */
    private static final double WIRE = 0.7;
    private static final double APART = 5.1;
    private static final double PLATE = 1;
    private static final double GAP = 0.05;
    private static final double NUT = 1.25;
    /** The shackle: how thick its plates are and how round their ends; how round its bush is and its bolts. */
    private static final double CHEEK = 0.6;
    private static final double END = 2.2;
    private static final double BUSH = 2;
    private static final double BOLT = 0.75;

    /** The two U-bolts and their plate. */
    Part bolts() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("pad", points.seat());
        final LeafSpring spring = points.spring();
        final double leg = spring.wide() / 2 + WIRE + GAP;
        final double top = spring.deep() + spring.thick() / 2 + WIRE + GAP;
        final double under = -LeafPoints.PERCH - LeafPoints.TUBE - GAP;
        final List<Mesh> made = new ArrayList<>();
        made.add(shapes.box(at(0, under - PLATE / 2, 0), 2 * leg + 3, PLATE, 2 * APART + 3));
        for (final int along : List.of(1, -1)) {
            final double z = along * APART;
            made.add(shapes.pipe(List.of(at(-leg, under, z), at(-leg, top, z), at(leg, top, z), at(leg, under, z)),
                    WIRE));
            for (final int side : List.of(1, -1)) {
                made.add(new Shapes(6).drum(at(side * leg, under - PLATE - 1.2, z), at(side * leg, under - PLATE, z),
                        NUT));
            }
        }
        return MADE.part("rear spring U-bolts", Group.SPRINGS, true, named, shapes.joined(made));
    }

    /** The shackle. */
    Part shackle() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        final Vec3 pivot = points.pivot();
        final Vec3 eye = points.rearEye();
        named.put("pivot", pivot);
        named.put("eye", eye);
        final double half = points.spring().wide() / 2;
        final double cheek = half + GAP + CHEEK / 2;
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            final Vec3 off = ACROSS.times(side * cheek);
            made.add(plate(pivot.plus(off), eye.plus(off)));
        }
        made.add(shapes.drum(pivot.minus(ACROSS.times(half + GAP)), pivot.plus(ACROSS.times(half + GAP)), BUSH));
        made.add(through(pivot, cheek + CHEEK / 2 + 0.7));
        made.add(through(eye, cheek + CHEEK / 2 + 0.7));
        return MADE.part("rear spring shackle", Group.LINKS, true, named, shapes.joined(made));
    }

    /** One of its plates, from {@code from} to {@code to}, its ends rounded about them. */
    private Mesh plate(final Vec3 from, final Vec3 to) {
        final Vec3 way = to.minus(from);
        return new Plate(new Outlines(24).slot(new Spot(way.length() / 2, 0), way.length() + 2 * END, 2 * END),
                List.of(), from, way, way.cross(ACROSS).unit(), CHEEK).mesh();
    }

    private Mesh through(final Vec3 at, final double reach) {
        return shapes.drum(at.minus(ACROSS.times(reach)), at.plus(ACROSS.times(reach)), BOLT);
    }

    /** A place {@code x} out from the spring's middle, {@code up} over where it stands and {@code along} ahead. */
    private Vec3 at(final double x, final double up, final double along) {
        return points.seat().plus(new Vec3(x, up, along));
    }
}
