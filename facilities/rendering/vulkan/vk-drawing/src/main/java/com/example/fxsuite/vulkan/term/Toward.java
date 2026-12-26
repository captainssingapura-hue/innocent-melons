package com.example.fxsuite.vulkan.term;

/**
 * The four ways along a plane that a bake's picture of a horizon looks ({@link Fact#HORIZON}), and which of a point's
 * four bytes says how high it is that way: said here and nowhere else, for whoever takes such a picture and whoever
 * wears it. How high is a share of the way from the plane itself, nothing, to straight out of it, one.
 */
public enum Toward {

    RIGHT(16),
    UP(8),
    LEFT(0),
    DOWN(24);

    private static final int BRIGHTEST = 255;

    private final int at;

    Toward(final int at) {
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
            case RIGHT -> picture.number();
            case UP -> picture.second();
            case LEFT -> picture.third();
            case DOWN -> picture.solid();
        };
    }
}
