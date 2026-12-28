package melons.innocent.frame.trailer.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * The crank that winds a trailer's landing legs, hanging down beside the left one: a bar bent out and back in, a grip
 * at its end, a fork at its top hinged on the shaft.
 *
 * @param end   the middle of the shaft's end
 * @param shaft how far round the shaft is
 */
record LegCrank(Vec3 end, double shaft) {

    /** How far in from the shaft's end it is hinged. */
    static final double HINGE = 4.6;
    private static final int ROUND = 16;
    private static final double BAR = 1.1;
    private static final double GRIP = 1.5;
    private static final double GRIP_LONG = 4.5;
    /** The fork's two cheeks: how far off the shaft, how thick, how far they reach each way; and its pins. */
    private static final double OFF = 0.1;
    private static final double CHEEK = 0.6;
    private static final double REACH = 1.8;
    private static final double UNDER = 4.6;
    private static final double BRIDGE = 2.4;
    private static final double PIN = 0.6;

    /** How the bar runs, from under the hinge: so far out from there, and so far down. */
    private static final List<double[]> RUN = List.of(new double[] {1, 3.4}, new double[] {12.6, 19.5},
            new double[] {13.9, 22.7}, new double[] {12.6, 26}, new double[] {-7.7, 43}, new double[] {-9.6, 47},
            new double[] {-8.4, 50.6}, new double[] {-2, 60.3});

    TrailerPiece piece(final String name) {
        final Shapes shapes = new Shapes(ROUND);
        final Vec3 hinge = new Vec3(end.x() + HINGE, end.y(), end.z());
        final List<Vec3> path = RUN.stream().map(p -> hinge.plus(new Vec3(-p[0], -p[1], 0))).toList();
        final List<Mesh> forms = new ArrayList<>(List.of(shapes.pipe(path, BAR)));
        final Vec3 last = path.getLast();
        final Vec3 way = last.plus(path.get(path.size() - 2).times(-1)).unit();
        forms.add(shapes.drum(last.plus(way.times(-GRIP_LONG * 2)), last.plus(way.times(0.2)), GRIP));
        final double in = shaft + OFF;
        final Slabs slabs = new Slabs();
        forms.add(slabs.box(hinge.plus(new Vec3(-REACH, -UNDER, -in)), hinge.plus(new Vec3(REACH, -BRIDGE, in))));
        for (final int side : List.of(1, -1)) {
            forms.add(slabs.box(hinge.plus(new Vec3(-REACH, -UNDER, side > 0 ? in : -in - CHEEK)),
                    hinge.plus(new Vec3(REACH, REACH, side > 0 ? in + CHEEK : -in))));
            forms.add(shapes.drum(hinge.plus(new Vec3(0, 0, side * shaft)), hinge.plus(new Vec3(0, 0, side
                    * (in + CHEEK + 0.3))), PIN));
        }
        return new TrailerPiece(name, new ServiceParts.LegCrank(), Group.COUPLING, new Made(Material.STEEL, false),
                false, new LinkedHashMap<>(), forms);
    }
}
