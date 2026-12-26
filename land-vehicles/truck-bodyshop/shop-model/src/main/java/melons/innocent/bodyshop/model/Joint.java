package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.core.Joining;

/**
 * Where one piece is joined to another; on the right, where it is on both sides.
 *
 * @param carrier the one it is carried by
 * @param carried the one carried
 * @param at      where they meet
 * @param joining what kind of joint it is
 */
record Joint(String carrier, String carried, Vec3 at, Joining joining) {

    /** A weld. */
    Joint(final String carrier, final String carried, final Vec3 at) {
        this(carrier, carried, at, Joining.WELDED);
    }
}
