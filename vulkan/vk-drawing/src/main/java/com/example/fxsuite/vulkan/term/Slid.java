package com.example.fxsuite.vulkan.term;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * What a rule is given that says of each point of a mesh how far it has slid between the two heights it knows: where
 * the point is, at the height that is its own, from the spot the rule goes by, which is the eye unless somebody says
 * another; three numbers of a band, which mean whatever the rule has them mean; and a way on the level. The same in the
 * shader and in Java's working. The names are said here once, for the rules that read them, the shaders that declare
 * them and the sample that gives them.
 */
public record Slid() {

    private static final String FROM = "fromEye";
    private static final String BAND = "draw.band";
    private static final String WAY_ACROSS = "draw.wayAcross";
    private static final String WAY_ALONG = "draw.wayAlong";
    private static final String MOVED = "draw.moved";

    /** Where the point is from the spot, at its own height: across, up and along the world, in centimetres. */
    public Point from() {
        return new Point(new Given(FROM, 3));
    }

    /** The three numbers told of a band. */
    public Point band() {
        return new Point(new Given(BAND, 3));
    }

    /** How much of the way told lies across the world, and how much along it. */
    public Real wayAcross() {
        return new Real(new Given(WAY_ACROSS, 1));
    }

    public Real wayAlong() {
        return new Real(new Given(WAY_ALONG, 1));
    }

    /** What the shader calls where the point is from the spot. */
    public String fromName() {
        return FROM;
    }

    /** What the shader calls how far the eye is from the spot. */
    public String movedName() {
        return MOVED;
    }

    /** A sample of a point so far {@code from} the spot, a band told, and a way. */
    public Sample sample(final Vec3 from, final Vec3 band, final double across, final double along) {
        return new Sample().with(FROM, from.x(), from.y(), from.z()).with(BAND, band.x(), band.y(), band.z())
                .with(WAY_ACROSS, across).with(WAY_ALONG, along);
    }
}
