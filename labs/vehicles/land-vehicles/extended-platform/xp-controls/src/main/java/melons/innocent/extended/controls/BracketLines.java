package melons.innocent.extended.controls;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * What a steering column hangs by, said as figures, in the frame of what it is in, as if the driver sat on the right.
 *
 * @param inner where on what it is bolted to its plate's inner edge is, halfway up
 * @param outer and its outer
 * @param high  how high the plate is
 * @param from  how far down the column from the wheel its cheeks begin
 * @param to    and end
 */
public record BracketLines(Vec3 inner, Vec3 outer, double high, double from, double to) {

    /** How far along the plate's face is, {@code across}. */
    double face(final double across) {
        return inner.z() + (outer.z() - inner.z()) * (across - inner.x()) / (outer.x() - inner.x());
    }

    /** The plate's middle. */
    public Vec3 middle() {
        return inner.plus(outer).times(0.5);
    }
}
