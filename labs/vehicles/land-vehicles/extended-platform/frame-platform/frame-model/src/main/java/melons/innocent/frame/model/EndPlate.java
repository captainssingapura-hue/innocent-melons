package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * The plate at a crossmember's end where it is bolted to a rail: against the rail's inner side, following it, with a
 * bolt's head near each corner. In the crossmember's own frame. The bolts' shanks, inside the rail, are not drawn.
 *
 * @param wide  how wide it is, along the frame
 * @param high  how high it is
 * @param thick how thick it is
 * @param face  how far out the rail's side is, at each place ahead of the crossmember's middle
 * @param side  on the right (1) or the left (-1)
 */
public record EndPlate(double wide, double high, double thick, DoubleUnaryOperator face, int side) {

    private static final int PIECES = 12;
    /** A bolt's head: from its middle to its corners, how deep it is, and how far its middle is from the edges. */
    private static final double HEAD = 1.2;
    private static final double DEEP = 0.9;
    private static final double FROM_EDGE = 1.4;

    /** It and its bolts' heads. */
    public List<Mesh> meshes() {
        final List<Mesh> all = new ArrayList<>();
        all.add(plate());
        for (final int ahead : List.of(1, -1)) {
            for (final int up : List.of(1, -1)) {
                final double u = ahead * (wide / 2 - FROM_EDGE);
                final double x = Math.min(face.applyAsDouble(u - HEAD), face.applyAsDouble(u + HEAD)) - thick;
                final double v = up * (high / 2 - FROM_EDGE);
                all.add(new Shapes(6).drum(new Vec3(side * x, v, u), new Vec3(side * (x - DEEP), v, u), HEAD));
            }
        }
        return all;
    }

    private Mesh plate() {
        final Skin skin = new Skin();
        for (int k = 0; k < PIECES; k++) {
            final double a = wide * k / PIECES - wide / 2;
            final double b = wide * (k + 1) / PIECES - wide / 2;
            skin.flat(new Vec3(side, 0, 0), at(a, 1, 0), at(b, 1, 0), at(b, -1, 0), at(a, -1, 0));
            skin.flat(new Vec3(-side, 0, 0), at(a, 1, thick), at(b, 1, thick), at(b, -1, thick), at(a, -1, thick));
            for (final int up : List.of(1, -1)) {
                skin.flat(new Vec3(0, up, 0), at(a, up, 0), at(b, up, 0), at(b, up, thick), at(a, up, thick));
            }
        }
        for (final int ahead : List.of(1, -1)) {
            final double u = ahead * wide / 2;
            skin.flat(new Vec3(0, 0, ahead), at(u, 1, 0), at(u, 1, thick), at(u, -1, thick), at(u, -1, 0));
        }
        return skin.formed();
    }

    /** On its edge at the top ({@code up} 1) or the bottom (-1), {@code in} from the rail's side. */
    private Vec3 at(final double u, final int up, final double in) {
        return new Vec3(side * (face.applyAsDouble(u) - in), up * high / 2, u);
    }
}
