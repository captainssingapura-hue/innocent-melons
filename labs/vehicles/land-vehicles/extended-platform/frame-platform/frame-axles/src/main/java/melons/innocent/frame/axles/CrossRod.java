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
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The rod that keeps a truck's rear axle from going aside: a tube with a bushed eye at each end, its bolts along the
 * truck, from the left rail over the axle to a post on its right arm. In centimetres.
 *
 * @param held  its eye on the frame
 * @param foot  its eye on the axle
 * @param apart how far apart the ears it is held between are
 * @param thick how thick those are
 */
record CrossRod(Vec3 held, Vec3 foot, double apart, double thick) {

    /** What it is called, after which axle's it is. */
    static final String NAME = "transverse rod";
    private static final Vec3 ALONG = new Vec3(0, 0, 1);
    private static final int ROUND = 24;
    private static final double EYE = 3;
    private static final double BOLT = 1.15;
    private static final double TUBE = 2.2;
    private static final double WALL = 0.7;
    private static final double SLACK = 0.5;

    /** It, of the axle {@code called} so. */
    Part part(final String called) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("held", held);
        named.put("axle", foot);
        final Vec3 way = foot.minus(held).unit();
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> made = new ArrayList<>();
        final Vec3 a = held.plus(way.times(EYE - 0.4));
        final Vec3 b = foot.minus(way.times(EYE - 0.4));
        made.add(new Sleeve(a.plus(b).times(0.5), way, b.minus(a).length(), TUBE, TUBE - WALL, ROUND).mesh());
        final double cheeks = apart / 2 + thick + 0.05;
        for (final Vec3 at : List.of(held, foot)) {
            made.add(new Sleeve(at, ALONG, apart - SLACK, EYE, BOLT - 0.05, ROUND).mesh());
            made.add(shapes.drum(at.minus(ALONG.times(cheeks + 1)), at.plus(ALONG.times(cheeks + 1)), BOLT));
            for (final int side : List.of(1, -1)) {
                made.add(new Shapes(6).drum(at.plus(ALONG.times(side * cheeks)), at.plus(ALONG.times(side
                        * (cheeks + 1))), 1.7 * BOLT));
            }
        }
        return new Making(new Made(Material.STEEL, false)).part(called + NAME, Group.LINKS, false, named,
                shapes.joined(made)).as(new AxleParts.PanhardRod());
    }
}
