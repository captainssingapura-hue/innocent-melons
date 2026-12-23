package com.example.fxsuite.vulkan.term;

/**
 * The pictures a thing drawn wears, where a surface reads any: one stack of them for every look of a frame, and, told
 * with each thing drawn, the first of the layers that are its own. The names are said here once, for the terms that
 * read them ({@link Pictured}), the shader that declares them and the sample that gives them.
 */
public record Worn() {

    private static final String PICTURES = "pictures";
    /** What the first of a thing's layers goes by: among what is told with each thing drawn. */
    private static final String LAYER = "draw.layer";
    /** What how many times as far off a thing is to seem goes by, among the same. */
    private static final String COARSENED = "draw.coarsened";

    /** The first of the layers that whatever is being drawn wears. */
    public Real layer() {
        return new Real(new Given(LAYER, 1));
    }

    /** What the shader calls the stack of pictures. */
    public String picturesName() {
        return PICTURES;
    }

    /**
     * The shader's code for what the stack has at {@code across}, {@code down} and {@code layer}, as coarse as the
     * card finds a pixel to cover there; and coarser yet, for a thing that is to seem further off than it is.
     */
    String read(final String across, final String down, final String layer) {
        return "texture(" + PICTURES + ", vec3(" + across + ", " + down + ", " + layer + "), log2(" + COARSENED + "))";
    }

    /** {@code sample}, and the pictures there: {@code layers}, the thing's own beginning at {@code first}. */
    public Sample given(final Sample sample, final Layers layers, final int first) {
        return sample.with(LAYER, first).wearing(layers);
    }
}
