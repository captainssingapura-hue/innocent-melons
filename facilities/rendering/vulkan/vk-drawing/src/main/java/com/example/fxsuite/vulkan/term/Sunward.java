package com.example.fxsuite.vulkan.term;

/**
 * The way toward the sun, for a surface that has to know it: one that stands for a finer surface whose own parts keep
 * the sun from each other. Its colour is no light's business and asks nothing of it. In the shader it is what the frame
 * is told; in Java's working, what the lighting gives the sample.
 */
public record Sunward() {

    /** What the way the sun shines goes by where it is given: among what a frame is told. */
    private static final String SHINES = "frame.sunTowards";
    /** What the sun's own light goes by there. */
    private static final String LIGHT = "frame.sun";
    /** What the way a point of a thing faces goes by. */
    private static final String FACES = "faces";
    /** What where a point is from the eye goes by. */
    private static final String FROM = "from";

    /** The sun's light, red, green and blue apart: nothing by night with no moon. */
    public Colour light() {
        return new Colour(new Given(LIGHT, 3));
    }

    /**
     * {@code sample}, lit from straight above by no light at all, facing it, and seen from a metre over it: what a surface that asks the sun's
     * way is worked out under where nothing is known of the light, as its colour from afar is.
     */
    public Sample unlit(final Sample sample) {
        return sample.with(SHINES, 0, -1, 0).with(LIGHT, 0, 0, 0).with(FACES, 0, 1, 0)
                .with(FROM, 0, -100, 0);
    }

    /** From the point toward the sun, one long. */
    public Direction way() {
        return new Direction(new Given(SHINES, 3)).unit().negated();
    }
}
