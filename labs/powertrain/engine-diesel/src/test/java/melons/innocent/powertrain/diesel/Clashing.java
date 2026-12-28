package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Shared;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * Whether some of an engine's parts are in any others of it, at rest and turned on from there.
 *
 * @param whole the engine
 * @param parts its parts
 * @param some  those looked at
 */
record Clashing(DieselSoFar whole, List<Part> parts, List<Part> some) {

    /** How much of each other two parts may seem to share, in cubic centimetres, looked at so finely. */
    private static final double TOUCHING = 0.3;
    private static final double FINE = 0.25;

    /** Each two that are in each other, and how much. */
    List<String> found() {
        final List<String> wrong = new ArrayList<>();
        for (final double turned : List.of(0.0, 131.0)) {
            final List<Mesh> now = parts.stream().map(p -> moved(p, turned)).toList();
            final List<double[]> boxes = now.stream().map(this::box).toList();
            for (int a = 0; a < parts.size(); a++) {
                for (int b = a + 1; b < parts.size(); b++) {
                    if (looked(parts.get(a), parts.get(b), turned) && meet(boxes.get(a), boxes.get(b))) {
                        final double shared = new Shared(now.get(a), now.get(b), FINE).volume();
                        if (shared > TOUCHING) {
                            wrong.add(turned + ": " + parts.get(a).name() + " in " + parts.get(b).name() + " "
                                    + shared);
                        }
                    }
                }
            }
        }
        return wrong;
    }

    /** Whether to look at these two: one of them is of those asked for, and one has moved if the engine has turned. */
    private boolean looked(final Part a, final Part b, final double turned) {
        return (some.contains(a) || some.contains(b)) && (turned == 0 || whole.moves(a) || whole.moves(b));
    }

    /** From where to where it is, each way. */
    private double[] box(final Mesh form) {
        final double[] box = new double[6];
        final List<ToDoubleFunction<Vec3>> ways = List.of(Vec3::x, Vec3::y, Vec3::z);
        for (int i = 0; i < 3; i++) {
            box[i] = form.points().stream().mapToDouble(ways.get(i)).min().orElseThrow();
            box[i + 3] = form.points().stream().mapToDouble(ways.get(i)).max().orElseThrow();
        }
        return box;
    }

    private boolean meet(final double[] a, final double[] b) {
        for (int i = 0; i < 3; i++) {
            if (a[i] > b[i + 3] - 0.02 || b[i] > a[i + 3] - 0.02) {
                return false;
            }
        }
        return true;
    }

    private Mesh moved(final Part part, final double turned) {
        return new Merged(List.of(new Merged.Placed(part.form(), whole.moved(part, turned)))).mesh();
    }
}
