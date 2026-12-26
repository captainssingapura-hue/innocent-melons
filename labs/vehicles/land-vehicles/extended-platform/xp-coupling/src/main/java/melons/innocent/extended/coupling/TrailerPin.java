package melons.innocent.extended.coupling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.List;

/**
 * The pin under a semitrailer's nose that it is drawn by, as figures: a neck two inches across that the jaws shut
 * round, wider over it and under it, so that it cannot lift out. The neck and the wide parts are published; how far
 * down each is is the common standard's as it is remembered, not read. In centimetres.
 *
 * @param neck   how far round its neck is
 * @param wide   how far round it is over that and under
 * @param from   how far under the trailer's plate its neck begins
 * @param to     where that ends
 * @param length how far down it reaches
 */
public record TrailerPin(double neck, double wide, double from, double to, double length) {

    private static final int ROUND = 40;

    /** The two-inch one. */
    public TrailerPin() {
        this(2.54, 3.65, 3.5, 7, 8.4);
    }

    /** It, the trailer's plate lying on a fifth wheel's top at {@code at}: its three lengths, each a closed form. */
    public List<Mesh> meshes(final Vec3 at) {
        final Shapes shapes = new Shapes(ROUND);
        return List.of(shapes.drum(under(at, 0), under(at, from), wide), shapes.drum(under(at, from), under(at, to),
                neck), shapes.drum(under(at, to), under(at, length), wide));
    }

    private Vec3 under(final Vec3 at, final double down) {
        return at.minus(new Vec3(0, down, 0));
    }
}
