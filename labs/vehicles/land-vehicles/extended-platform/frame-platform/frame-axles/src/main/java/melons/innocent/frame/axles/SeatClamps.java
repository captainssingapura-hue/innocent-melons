package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What clamps a truck's trailing leaves to its axle's arm, said as the right one: a plate on the leaves, two bolts bent
 * to a U over it and down either side of the arm, and a plate under that with their nuts.
 *
 * @param points the axle's points
 * @param shapes what it is shaped with
 */
record SeatClamps(TandemPoints points, Shapes shapes) {

    /** What it is called, after which axle's it is. */
    static final String NAME = "spring U-bolts";
    private static final double GAP = 0.05;
    private static final double WIRE = 0.8;
    private static final double PLATE = 1;
    private static final double UNDER = 1.5;
    private static final double NUT = 1.5;
    private static final double END = 0.6;

    /** It. */
    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("pad", points.seat());
        final double half = points.axle().box().half();
        final double leg = points.axle().leaf().wide() / 2 + WIRE + GAP;
        final double apart = half + WIRE + 2 * GAP;
        final double on = points.axle().leaf().high() + GAP;
        final double low = -TrailingLeaf.PAD - 2 * half - GAP;
        final double crown = on + PLATE + WIRE;
        final double nut = low - UNDER;
        final List<Mesh> made = new ArrayList<>(List.of(
                shapes.box(at(0, on + PLATE / 2, 0), 2 * (leg - WIRE) - GAP, PLATE, 2 * (apart + WIRE)),
                shapes.box(at(0, low - UNDER / 2, 0), 2 * (leg + 1.4), UNDER, 2 * (apart + 1.4))));
        for (final int along : List.of(1, -1)) {
            final double z = along * apart;
            made.add(shapes.pipe(List.of(at(-leg, nut - NUT - END, z), at(-leg, crown, z), at(leg, crown, z),
                    at(leg, nut - NUT - END, z)), WIRE));
            for (final int side : List.of(1, -1)) {
                made.add(new Shapes(6).drum(at(side * leg, nut - NUT, z), at(side * leg, nut + GAP, z), 1.5));
            }
        }
        return new Making(new Made(Material.STEEL, false)).part(points.called() + NAME, Group.SPRINGS, true, named,
                shapes.joined(made)).as(new AxleParts.SpringClamps());
    }

    private Vec3 at(final double x, final double up, final double along) {
        return points.seat().plus(new Vec3(x, up, along));
    }
}
