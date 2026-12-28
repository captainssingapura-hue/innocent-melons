package melons.innocent.parts.checks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.PartAt;

import java.util.function.ToDoubleFunction;

/**
 * How much steel two parts both have at one place, looked for where they come near each other, in cuts straight across
 * the frame.
 *
 * @param a      one part
 * @param at     where it stands
 * @param b      the other
 * @param there  where that stands
 */
public record Overlap(PartAt a, Vec3 at, PartAt b, Vec3 there) {

    private static final double FINE = 0.1;
    private static final double APART = 0.37;

    /** How many places are in the steel of both. */
    public int places() {
        final Mesh one = a.shape().form();
        final Mesh other = b.shape().form();
        final double left = Math.max(least(one, Vec3::x) + at.x(), least(other, Vec3::x) + there.x());
        final double right = Math.min(most(one, Vec3::x) + at.x(), most(other, Vec3::x) + there.x());
        final double low = Math.max(least(one, Vec3::y) + at.y(), least(other, Vec3::y) + there.y());
        final double high = Math.min(most(one, Vec3::y) + at.y(), most(other, Vec3::y) + there.y());
        final double back = Math.max(least(one, Vec3::z) + at.z(), least(other, Vec3::z) + there.z());
        final double front = Math.min(most(one, Vec3::z) + at.z(), most(other, Vec3::z) + there.z());
        int both = 0;
        if (left < right && low < high) {
            for (double z = back + 0.013; z < front; z += APART) {
                final CutAcross p = new CutAcross(one, z - at.z());
                final CutAcross q = new CutAcross(other, z - there.z());
                for (double x = left + 0.017; x < right; x += FINE) {
                    for (double y = low + 0.019; y < high; y += FINE) {
                        both += p.steel(x - at.x(), y - at.y()) && q.steel(x - there.x(), y - there.y()) ? 1 : 0;
                    }
                }
            }
        }
        return both;
    }

    private double most(final Mesh mesh, final ToDoubleFunction<Vec3> way) {
        return mesh.points().stream().mapToDouble(way).max().orElseThrow();
    }

    private double least(final Mesh mesh, final ToDoubleFunction<Vec3> way) {
        return mesh.points().stream().mapToDouble(way).min().orElseThrow();
    }
}
