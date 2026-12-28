package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A form being put together of flat faces, each with its corners in order round it, to the left seen from outside. A
 * face with no size to it is left out, so whoever forms a thing need not mind where two of its corners come together.
 */
final class Faces {

    private static final double NOTHING = 1e-9;

    private final Forming forming = new Forming(new Vec3(0, 0, 0));

    Faces three(final Vec3 a, final Vec3 b, final Vec3 c) {
        final Vec3 out = b.minus(a).cross(c.minus(a));
        if (out.length() > NOTHING) {
            final int first = forming.point(a, out);
            forming.point(b, out);
            forming.point(c, out);
            forming.faced(first, first + 1, first + 2);
        }
        return this;
    }

    Faces four(final Vec3 a, final Vec3 b, final Vec3 c, final Vec3 d) {
        return three(a, b, c).three(a, c, d);
    }

    Mesh formed() {
        return forming.formed();
    }
}
