package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * How a leaf spring lies, seen from the side: flat where it is clamped to the axle, and bent up from there toward each
 * end, as much the one way as the other. A place on it is said by how far along its longest leaf it is from the
 * middle, ahead more than nought and behind less, and how far under that leaf's middle line.
 *
 * @param middle  the middle of its longest leaf, over the axle
 * @param pitch   how far it is tipped, its front up, in radians
 * @param curve   how much it is bent: one over how round; more than nought, its ends up
 * @param clamped how far from its middle it is clamped flat
 */
public record Bent(Vec3 middle, double pitch, double curve, double clamped) {

    private static final double FLAT = 1e-9;

    /** Where the place {@code along} it and {@code under} it is. */
    public Vec3 place(final double along, final double under) {
        final double side = Math.signum(along);
        final double bent = Math.max(0, Math.abs(along) - clamped);
        final double turn = curve * bent;
        final double on = Math.abs(curve) < FLAT ? bent : Math.sin(turn) / curve;
        final double up = Math.abs(curve) < FLAT ? 0 : (1 - Math.cos(turn)) / curve;
        final double ahead = side * (Math.min(Math.abs(along), clamped) + on + under * Math.sin(turn));
        return middle.plus(tipped(ahead, up - under * Math.cos(turn)));
    }

    /** The way square to it there, upward. */
    public Vec3 up(final double along) {
        final double turn = curve * Math.max(0, Math.abs(along) - clamped);
        return tipped(-Math.signum(along) * Math.sin(turn), Math.cos(turn));
    }

    /** The same, bent {@code other} instead. */
    public Bent curved(final double other) {
        return new Bent(middle, pitch, other, clamped);
    }

    private Vec3 tipped(final double ahead, final double up) {
        return new Vec3(0, ahead * Math.sin(pitch) + up * Math.cos(pitch),
                ahead * Math.cos(pitch) - up * Math.sin(pitch));
    }
}
