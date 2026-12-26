package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Blocks;

/**
 * One edge of a deck, the right one or the back one, so that what stands along either is said once: out from the back
 * of its rail, up, and along it, ahead or to the right.
 *
 * @param tail whether it is the back one
 * @param at   how far out that is, or how far back
 */
record BedEdge(boolean tail, double at) {

    /** What lies between these. */
    Mesh box(final double in, final double out, final double low, final double high, final double from,
             final double to) {
        return tail ? new Blocks().box(from, to, low, high, at - out, at - in)
                : new Blocks().box(at + in, at + out, low, high, from, to);
    }

    /** The place so far {@code out}, {@code up} and {@code along}. */
    Vec3 at(final double out, final double up, final double along) {
        return tail ? new Vec3(along, up, at - out) : new Vec3(at + out, up, along);
    }
}
