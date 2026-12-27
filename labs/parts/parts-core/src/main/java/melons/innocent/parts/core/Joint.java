package melons.innocent.parts.core;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Where one piece is joined to another; on the right, where it is on both sides.
 *
 * @param carrier the one it is carried by
 * @param carried the one carried
 * @param at      where they meet
 * @param joining what kind of joint it is
 */
public record Joint(String carrier, String carried, Vec3 at, Joining joining) {

    /** A weld. */
    public Joint(final String carrier, final String carried, final Vec3 at) {
        this(carrier, carried, at, Joining.WELDED);
    }
}
