package com.example.fxsuite.vulkan.term;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Where a point is in the world, and what light there is there, for a surface that goes by both: one that stands for
 * something that lies over a land, as a wood does, and reads of the land by where it is. In the shader both are what
 * the
 * frame is told; in Java's working, what the sample says.
 */
public record Standpoint() {

    private static final String FROM = "from";
    private static final String EYE = "frame.eye";
    private static final String SUN = "frame.sun";
    private static final String AMBIENT = "frame.ambient";

    /** Across, up and along the world from its middle, in centimetres. */
    public Point at() {
        return new Point(new Three(new Given(EYE, 3)).plus(new Three(new Given(FROM, 3))).node());
    }

    /** How far from the eye a point is, in centimetres. */
    public Real away() {
        final Three from = new Three(new Given(FROM, 3));
        return from.dot(from).root();
    }

    /**
     * How light a level thing is with {@code sunned} of the sun's light on it, of how light it is with all of it, the
     * sun
     * {@code up} over it, one straight above: some of what lights anything comes from everywhere alike.
     */
    public Real light(final Real sunned, final Real up) {
        final Real sun = new Three(new Given(SUN, 3)).picked(Shaped.SECOND).times(up);
        final Real rest = new Three(new Given(AMBIENT, 3)).picked(Shaped.SECOND);
        return rest.plus(sun.times(sunned)).over(rest.plus(sun).most(new Real(1e-9)));
    }

    /** {@code sample}, and where the eye is there. */
    public Sample given(final Sample sample, final Vec3 eye) {
        return sample.with(EYE, eye.x(), eye.y(), eye.z());
    }
}
