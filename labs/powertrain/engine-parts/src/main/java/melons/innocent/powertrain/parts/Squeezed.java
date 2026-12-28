package melons.innocent.powertrain.parts;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * What squeezes a spring shorter along its axis, its foot staying put.
 *
 * @param foot   where its foot is
 * @param way    the way up it
 * @param fitted how long it is before
 */
public record Squeezed(Vec3 foot, Vec3 way, double fitted) {
    /** What carries it, squeezed {@code by} shorter. */
    public Mat4 by(final double by) {
        final double f = by / fitted;
        final double[] m = new double[16];
        final double[] w = {way.x(), way.y(), way.z()};
        final double[] p = {foot.x(), foot.y(), foot.z()};
        for (int i = 0; i < 3; i++) {
            double moved = 0;
            for (int j = 0; j < 3; j++) {
                m[i * 4 + j] = (i == j ? 1 : 0) - f * w[i] * w[j];
                moved += m[i * 4 + j] * p[j];
            }
            m[i * 4 + 3] = p[i] - moved;
        }
        m[15] = 1;
        return new Mat4(m);
    }
}
