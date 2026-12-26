package com.example.fxsuite.vulkan.term;

/**
 * The way toward the eye, for a surface that has to know it: one that stands for a mass of finer things, which hides
 * the more of what is behind it the further the eye looks through it. In the shader it is had from where the point is
 * from the eye; in Java's working, from what the lighting gives the sample.
 */
public record Eyeward() {

    /** Where the point is from the eye, as the lighting has it. */
    private static final String FROM = "from";

    /** From the point toward the eye, one long. */
    public Direction way() {
        return new Point(new Given(FROM, 3)).back();
    }
}
