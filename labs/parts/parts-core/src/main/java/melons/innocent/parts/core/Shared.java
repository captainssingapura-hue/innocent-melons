package melons.innocent.parts.core;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * How much room two forms both take up, each where it stands: looked for in cuts straight across the car where their
 * boxes meet, a place being in a form where its skin goes round it, however many pieces the form is joined of.
 *
 * @param a     one form, where it stands
 * @param b     the other
 * @param apart how far apart the places looked at are
 */
public record Shared(Mesh a, Mesh b, double apart) {

    /** How many cubic centimetres. */
    public double volume() {
        final double[] p = box(a);
        final double[] q = box(b);
        final double[] low = new double[3];
        final double[] high = new double[3];
        for (int i = 0; i < 3; i++) {
            low[i] = Math.max(p[i], q[i]);
            high[i] = Math.min(p[i + 3], q[i + 3]);
            if (low[i] >= high[i]) {
                return 0;
            }
        }
        long both = 0;
        for (double z = low[2] + apart * 0.37; z < high[2]; z += apart) {
            final List<double[]> one = cut(a, z);
            final List<double[]> other = cut(b, z);
            for (double y = low[1] + apart * 0.41; y < high[1]; y += apart) {
                final List<double[]> crossed = crossed(one, y);
                final List<double[]> met = crossed(other, y);
                if (!crossed.isEmpty() && !met.isEmpty()) {
                    for (double x = low[0] + apart * 0.43; x < high[0]; x += apart) {
                        both += round(crossed, x) != 0 && round(met, x) != 0 ? 1 : 0;
                    }
                }
            }
        }
        return both * apart * apart * apart;
    }

    /** {@code mesh}'s edges at {@code z}: each from its lower end to its upper, and which way its skin faces. */
    private List<double[]> cut(final Mesh mesh, final double z) {
        final List<double[]> all = new ArrayList<>();
        for (int t = 0; t < mesh.triangles(); t++) {
            final Vec3[] c = {mesh.corner(t, 0), mesh.corner(t, 1), mesh.corner(t, 2)};
            final List<Vec3> met = new ArrayList<>();
            for (int k = 0; k < 3; k++) {
                final Vec3 p = c[k];
                final Vec3 q = c[(k + 1) % 3];
                if (p.z() > z != q.z() > z) {
                    met.add(p.plus(q.minus(p).times((z - p.z()) / (q.z() - p.z()))));
                }
            }
            if (met.size() == 2 && met.get(0).y() != met.get(1).y()) {
                final double out = c[1].minus(c[0]).cross(c[2].minus(c[0])).x();
                all.add(new double[] {met.get(0).x(), met.get(0).y(), met.get(1).x(), met.get(1).y(),
                        Math.signum(out)});
            }
        }
        return all;
    }

    /** Where those edges are crossed at {@code y}, and which way each faces. */
    private List<double[]> crossed(final List<double[]> edges, final double y) {
        return edges.stream().filter(e -> e[1] > y != e[3] > y)
                .map(e -> new double[] {e[0] + (e[2] - e[0]) * (y - e[1]) / (e[3] - e[1]), e[4]}).toList();
    }

    /** How many times the skin goes round {@code x}. */
    private int round(final List<double[]> crossed, final double x) {
        int round = 0;
        for (final double[] c : crossed) {
            round += c[0] > x ? (int) c[1] : 0;
        }
        return round;
    }

    private double[] box(final Mesh mesh) {
        final double[] box = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};
        for (final Vec3 p : mesh.points()) {
            final double[] at = {p.x(), p.y(), p.z()};
            for (int i = 0; i < 3; i++) {
                box[i] = Math.min(box[i], at[i]);
                box[i + 3] = Math.max(box[i + 3], at[i]);
            }
        }
        return box;
    }
}
