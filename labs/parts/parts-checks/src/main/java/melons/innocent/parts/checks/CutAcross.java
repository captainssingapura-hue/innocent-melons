package melons.innocent.parts.checks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/** A form cut straight across at one place along: where its steel is there. */
public final class CutAcross {

    private final List<double[]> lines = new ArrayList<>();

    public CutAcross(final Mesh mesh, final double along) {
        for (int t = 0; t < mesh.triangles(); t++) {
            final List<Vec3> met = new ArrayList<>();
            for (int k = 0; k < 3; k++) {
                final Vec3 a = mesh.corner(t, k);
                final Vec3 b = mesh.corner(t, (k + 1) % 3);
                if (a.z() > along != b.z() > along) {
                    met.add(a.plus(b.minus(a).times((along - a.z()) / (b.z() - a.z()))));
                }
            }
            if (met.size() == 2) {
                lines.add(new double[] {met.get(0).x(), met.get(0).y(), met.get(1).x(), met.get(1).y()});
            }
        }
    }

    /** Whether there is steel at {@code x} across and {@code y} up: an odd number of its sides to the right of there. */
    public boolean steel(final double x, final double y) {
        boolean in = false;
        for (final double[] l : lines) {
            if (l[1] > y != l[3] > y && x < l[0] + (l[2] - l[0]) * (y - l[1]) / (l[3] - l[1])) {
                in = !in;
            }
        }
        return in;
    }
}
