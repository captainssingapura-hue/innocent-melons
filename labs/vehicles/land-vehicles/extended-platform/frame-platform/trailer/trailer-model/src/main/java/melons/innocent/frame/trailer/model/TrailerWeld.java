package melons.innocent.frame.trailer.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Joining;

/**
 * Where two pieces of a trailer's frame touch and are joined.
 *
 * @param carrier what the one is called
 * @param carried what the other is
 * @param at      a place both reach to; on the right, where either is one of a pair
 * @param by      how they are joined
 */
record TrailerWeld(String carrier, String carried, Vec3 at, Joining by) {

    /** Two welded. */
    TrailerWeld(final String carrier, final String carried, final Vec3 at) {
        this(carrier, carried, at, Joining.WELDED);
    }

    /** What the one not called {@code name} is called. */
    String other(final String name) {
        return name.equals(carrier) ? carried : carrier;
    }

    boolean joins(final String name) {
        return name.equals(carrier) || name.equals(carried);
    }
}
