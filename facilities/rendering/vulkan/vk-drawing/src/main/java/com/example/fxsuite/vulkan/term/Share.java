package com.example.fxsuite.vulkan.term;

/**
 * The four numbers a bake's picture of a thing's shape has at each point ({@link Fact#RELIEF}), each from nothing to
 * one and kept in eight bits: which of a point's four bytes each is kept in is said here and nowhere else, for whoever
 * takes such a picture ({@link #packed}) and whoever wears it ({@link #read}).
 */
public enum Share {

    /** How far the surface stands out of the view's plane, from the least the view looks at to the most. */
    HEIGHT(16),
    /** How much of the open sky the point sees among its neighbours: one, where nothing near it hides any. */
    SHADE(8),
    /** How much of its colour is its own and not of the colour the thing is told: one grey, for all three. */
    OWN(0),
    /** How much of the point is the thing at all. */
    COVER(24);

    private static final int BRIGHTEST = 255;

    private final int at;

    Share(final int at) {
        this.at = at;
    }

    /** {@code share}, kept where this is kept in a point, and nothing else in it. */
    public int packed(final double share) {
        return (int) Math.round(Math.clamp(share, 0, 1) * BRIGHTEST) << at;
    }

    /** What {@code point} has of it. */
    public double of(final int point) {
        return (point >>> at & BRIGHTEST) / (double) BRIGHTEST;
    }

    /** It read of {@code picture}. */
    Real read(final Pictured picture) {
        return switch (this) {
            case HEIGHT -> picture.number();
            case SHADE -> picture.second();
            case OWN -> picture.third();
            case COVER -> picture.solid();
        };
    }
}
