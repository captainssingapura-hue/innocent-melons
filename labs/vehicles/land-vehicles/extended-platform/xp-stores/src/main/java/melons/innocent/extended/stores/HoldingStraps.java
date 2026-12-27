package melons.innocent.extended.stores;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Profiled;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Straps of flat steel over a tank, as many as there are places along it, all alike: each with an eye at both ends
 * round a pin, and through the last of those a bolt on that draws it tight.
 *
 * @param name  what they are called
 * @param over  the line a strap follows, square to the vehicle's length, from one end to the other
 * @param along where the straps' middles are along the vehicle
 * @param wide  how wide a strap is
 * @param thick how thick
 * @param bolt  how far on from its last pin the bolt goes
 */
public record HoldingStraps(String name, List<Spot> over, List<Double> along, double wide, double thick,
                            double bolt) {

    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final int ROUND = 16;
    private static final double PIN = 0.8;
    private static final double BOLT = 0.6;

    public HoldingStraps {
        over = List.copyOf(over);
        along = List.copyOf(along);
    }

    /** Them, their pins and their bolts, each a closed form. */
    List<Mesh> meshes() {
        final Shapes shapes = new Shapes(ROUND);
        final List<Spot> section = List.of(new Spot(-wide / 2, -thick / 2), new Spot(wide / 2, -thick / 2),
                new Spot(wide / 2, thick / 2), new Spot(-wide / 2, thick / 2));
        final List<Mesh> all = new ArrayList<>();
        for (final double at : along) {
            final List<Vec3> line = over.stream().map(s -> new Vec3(s.u(), s.v(), at)).toList();
            final Course course = new Course(line, 1);
            all.add(new Profiled(course, line.stream().map(p -> section).toList(), AHEAD).mesh());
            final Vec3 half = AHEAD.times(wide / 2);
            final Vec3 first = pin(line.getFirst(), line.get(1).minus(line.getFirst()), at);
            final Vec3 way = line.getLast().minus(line.get(line.size() - 2)).unit();
            final Vec3 last = pin(line.getLast(), way, at);
            all.add(shapes.drum(first.minus(half), first.plus(half), PIN));
            all.add(shapes.drum(last.minus(half), last.plus(half), PIN));
            all.add(shapes.drum(last, last.plus(way.times(bolt)), BOLT));
        }
        return all;
    }

    /** The middle of the pin at an end {@code on} the line, that running {@code way} there: outside it. */
    private Vec3 pin(final Vec3 on, final Vec3 way, final double at) {
        final double u = over.stream().mapToDouble(Spot::u).average().orElseThrow();
        final double v = over.stream().mapToDouble(Spot::v).average().orElseThrow();
        final Vec3 out = on.minus(new Vec3(u, v, at));
        final Vec3 along = way.unit();
        return on.plus(out.minus(along.times(out.dot(along))).unit().times(PIN));
    }

    /** They as a part of {@code kind}, one of a pair or not, its points {@code held} where they are held. */
    public Part part(final Leaf<?> kind, final boolean paired, final Map<String, Vec3> held) {
        return new Making(new Made(Material.STEEL, false)).part(name, Group.FUEL, paired, held,
                new Shapes(ROUND).joined(meshes())).as(kind);
    }
}
