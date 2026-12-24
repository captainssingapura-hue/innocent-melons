package com.example.fxsuite.vulkan.term;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Where a point is in the world, reckoned from where the thing drawn stands: for a surface that goes by what lies about
 * the thing and not by the thing's own form, as a tree does that is as dark as the wood it stands in. A thing drawn as
 * many copies stands in one place, and each copy's points are said from there, so a wood of them reads one picture of
 * itself by it. In the shader it is had from where the eye has the point and where it has the thing, so it is as steady
 * far from the world's middle as at it; in Java's working, from what the sample says of both.
 */
public record Stands() {

    /** Where the point is from the eye, as the lighting has it, and where the thing drawn is, as it is told. */
    private static final String FROM = "from";
    private static final String PLACED = "draw.placed[3].xyz";

    /** Across, up and along the world from where the thing stands, in centimetres. */
    public Point at() {
        return new Point(new Three(new Given(FROM, 3)).less(new Three(new Given(PLACED, 3))).node());
    }

    /** {@code sample}, and where the thing drawn is there, from the eye. */
    public Sample given(final Sample sample, final Vec3 placed) {
        return sample.with(PLACED, placed.x(), placed.y(), placed.z());
    }
}
