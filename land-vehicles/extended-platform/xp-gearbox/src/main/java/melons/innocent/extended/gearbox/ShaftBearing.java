package melons.innocent.extended.gearbox;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a shaft's end turns in: a ring on the shaft, one in the case, and the rollers between.
 *
 * @param out  how far round it is
 * @param in   how far round the shaft in it is
 * @param from from how far behind where the gearbox is bolted to its engine
 * @param to   to how far
 */
public record ShaftBearing(double out, double in, double from, double to) {

    /** How thick each ring is, as a share of all there is between shaft and case. */
    private static final double RING = 0.27;
    private static final double CLOSE = 0.92;

    /** Its form, about the line through {@code axis}. */
    public Mesh form(final Spot axis) {
        final double deep = out - in;
        final double ring = RING * deep;
        final double roller = deep / 2 - ring;
        final double middle = in + deep / 2;
        final Shapes shapes = new Shapes(12);
        final List<Mesh> all = new ArrayList<>(List.of(ring(out, out - ring, axis), ring(in + ring, in, axis)));
        final int count = (int) Math.floor(CLOSE * Math.PI * middle / roller);
        for (int i = 0; i < count; i++) {
            final double turn = 2 * Math.PI * i / count;
            final double x = axis.u() + middle * Math.cos(turn);
            final double y = axis.v() + middle * Math.sin(turn);
            all.add(shapes.drum(new Vec3(x, y, -from - 0.2), new Vec3(x, y, 0.2 - to), roller));
        }
        return shapes.joined(all);
    }

    private Mesh ring(final double outer, final double inner, final Spot axis) {
        return new TurnedPart(from, List.of(new TurnedPart.Step(to, outer, inner)), 48).form(axis);
    }
}
