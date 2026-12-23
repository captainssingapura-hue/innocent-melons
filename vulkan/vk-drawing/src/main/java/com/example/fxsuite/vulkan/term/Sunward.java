package com.example.fxsuite.vulkan.term;

/**
 * The way toward the sun, for a surface that has to know it: one that stands for a finer surface whose own parts keep
 * the sun from each other. Its colour is no light's business and asks nothing of it. In the shader it is what the frame
 * is told; in Java's working, what the lighting gives the sample.
 */
public record Sunward() {

    /** What the way the sun shines goes by where it is given: among what a frame is told. */
    private static final String SHINES = "frame.sunTowards";

    /** From the point toward the sun, one long. */
    public Direction way() {
        return new Direction(new Given(SHINES, 3)).unit().negated();
    }
}
