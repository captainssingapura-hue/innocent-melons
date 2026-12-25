package melons.innocent.extended.gearbox;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What shifts a gearbox by air, on its side: a base bolted to the case, the valves on that, what works out when to
 * shift under a lid, and the plug its wires come to.
 *
 * @param from  from how far behind where the gearbox is bolted to its engine
 * @param to    to how far
 * @param foot  how low it is, and how high
 * @param side  how far out what it is bolted to is
 * @param base  how thick its base is
 * @param deep  how far out from that its lid is
 * @param valve how far round each of its valves is, and how long
 * @param left  whether it is on the left
 */
public record ShiftBox(double from, double to, Spot foot, double side, double base, double deep, Spot valve,
                       boolean left) {

    private static final double IN = 1.5;
    private static final int VALVES = 4;

    /** Its form. */
    public Mesh form() {
        final Shapes shapes = new Shapes(20);
        final double high = foot.v() - foot.u();
        final double lid = foot.u() + 0.3 * high;
        final List<Mesh> all = new ArrayList<>(List.of(
                boxed(shapes, 0, base, foot, new Spot(from, to)),
                boxed(shapes, base, base + deep, new Spot(lid, foot.v() - IN), new Spot(from + IN, to - IN)),
                boxed(shapes, base, base + 0.6 * deep, new Spot(foot.u() + IN, lid - 0.4),
                        new Spot(to - 6, to - IN))));
        final double room = to - from - 2 * IN - 7;
        for (int i = 0; i < VALVES; i++) {
            final double along = from + IN + room * (i + 0.5) / VALVES;
            all.add(shapes.drum(at(base, (foot.u() + lid) / 2, along),
                    at(base + valve.v(), (foot.u() + lid) / 2, along), valve.u()));
        }
        return shapes.joined(all);
    }

    private Mesh boxed(final Shapes shapes, final double in, final double out, final Spot upright, final Spot along) {
        return shapes.box(at((in + out) / 2, (upright.u() + upright.v()) / 2, (along.u() + along.v()) / 2), out - in,
                upright.v() - upright.u(), along.v() - along.u());
    }

    private Vec3 at(final double out, final double up, final double along) {
        return new Vec3((left ? -1 : 1) * (side + out), up, -along);
    }
}
