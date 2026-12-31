package com.example.fxsuite.vulkan.term;

import java.util.List;

/**
 * What is read of what a frame had drawn before the thing being drawn, at the pixel or a little aside of it: done to
 * how far aside, across the picture and down it, as shares of the picture ({@link Beyond}). What comes of it is told
 * by the frame and not by those two: in the shader, the picture kept of what was drawn before and its depths; in
 * Java's working nothing is behind anything, so no colour and no end to how deep.
 */
public enum Past implements Op {
    /** The colours behind, red, green and blue, as light. */
    COLOURED(2, 3),
    /**
     * How far behind the surface what is behind it lies, centimetres along the eye's line; less than nothing where
     * what is read there is nearer than the surface.
     */
    DEEP(2, 1),
    /** Whether the frame keeps what was drawn before at all: one where it does, else nothing. */
    KEPT(0, 1);

    /** The furthest anything is taken to lie behind, centimetres: what lies behind where nothing does. */
    private static final double ENDLESS = 1e7;
    private static final String COLOURS = "beyond";
    private static final String DEPTHS = "beyondDepths";

    private final int takes;
    private final int makes;

    Past(final int takes, final int makes) {
        this.takes = takes;
        this.makes = makes;
    }

    /** What the picture of colours behind is called in a shader, and the picture of depths. */
    public String colours() {
        return COLOURS;
    }

    public String depths() {
        return DEPTHS;
    }

    @Override
    public int size(final List<Integer> of) {
        if (of.size() != takes || of.stream().anyMatch(size -> size != 1)) {
            throw new IllegalArgumentException(this + " is done to " + takes + " numbers, not " + of);
        }
        return makes;
    }

    /** What is behind is the frame's to say, and not told by what this is done to: never worked out beforehand. */
    @Override
    public boolean settled() {
        return false;
    }

    /** In Java's working nothing is behind anything. */
    @Override
    public double[] worked(final List<double[]> of) {
        return switch (this) {
            case COLOURED -> new double[] {0, 0, 0};
            case DEEP -> new double[] {ENDLESS};
            case KEPT -> new double[] {0};
        };
    }

    @Override
    public String written(final List<String> of) {
        if (this == KEPT) {
            return "(WIDE ? 1.0 : 0.0)";
        }
        final String there = "(gl_FragCoord.xy / vec2(textureSize(" + COLOURS + ", 0)) + vec2(" + of.get(0) + ", "
                + of.get(1) + "))";
        if (this == COLOURED) {
            return "texture(" + COLOURS + ", " + there + ").rgb";
        }
        // depth runs backwards from one at the nearest the camera sees: so far along its way a thing is the
        // nearest over its depth, and a pixel says both of itself
        return "min(((gl_FragCoord.z / gl_FragCoord.w) / max(texture(" + DEPTHS + ", " + there + ").r, 1e-9)"
                + " - 1.0 / gl_FragCoord.w) * length(from) * gl_FragCoord.w, " + ENDLESS + ")";
    }
}
