package com.example.fxsuite.vulkan.term;

import com.example.fxsuite.vulkan.form.Layers;

/**
 * The picture a thing drawn wears, where its surface reads any: one of a long list that every look of a frame is bound,
 * of layers of its own; which of the list it is told with each thing drawn, or with each copy of it. The names are said
 * here once, for the terms that read it ({@link Pictured}), the shaders that declare and hand it on, and the sample
 * that gives it. Whoever says what a surface is made of says none of this: a surface reads its own picture's layers,
 * and knows of no list.
 */
public record Worn() {

    private static final String PICTURES = "pictures";
    private static final String WORN = "worn";
    /** What how many times as far off a thing is to seem goes by, among what is told with each thing drawn. */
    private static final String COARSENED = "draw.coarsened";

    /** What the shaders call the list of pictures. */
    public String picturesName() {
        return PICTURES;
    }

    /** What the vertex shader hands on, and the fragment shader takes, as which of the list the thing wears. */
    public String wornName() {
        return WORN;
    }

    /**
     * The shader's code for what the thing's picture has at {@code across}, {@code down} and {@code layer}, as coarse
     * as the card finds a pixel to cover there; and coarser yet, for a thing that is to seem further off than it is.
     * One draw may make copies that wear different pictures, so the card is told the list's place is not one for all.
     */
    String read(final String across, final String down, final String layer) {
        return "texture(" + PICTURES + "[nonuniformEXT(int(" + WORN + "))], vec3(" + across + ", " + down + ", " + layer
                + "), log2(" + COARSENED + "))";
    }

    /** The same, as finely as the picture was made. */
    String finely(final String across, final String down, final String layer) {
        return "textureLod(" + PICTURES + "[nonuniformEXT(int(" + WORN + "))], vec3(" + across + ", " + down + ", " +
                layer
                + "), 0.0)";
    }

    /** {@code sample}, and the picture the thing there wears. */
    public Sample given(final Sample sample, final Layers picture) {
        return sample.wearing(picture);
    }
}
