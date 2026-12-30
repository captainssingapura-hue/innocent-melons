package com.example.fxsuite.vulkan.bench.film;

/**
 * Where a film is seen from and through what. A longer lens stands further off, for what the film is of to be as large
 * in it; as it was played, it is seen by the game's own camera, whatever the lens.
 *
 * @param angles from where
 * @param lens   through what
 * @param fills  how much of the picture's width what it is of fills: a share
 */
public record Aimed(Angles angles, Lens lens, double fills) {

    public Aimed {
        if (!(fills > 0)) {
            throw new IllegalArgumentException("what a film is of fills some of it: " + fills);
        }
    }

    /**
     * The shots of a film {@code seconds} long, its picture {@code shape} times as wide as high, of what is
     * {@code large} metres across.
     */
    public Shots shots(final double seconds, final double large, final double shape) {
        return angles.shots(seconds, lens.off(large / fills), lens.field(shape));
    }

    /** The least share of the way off it can stand nearer: no nearer than with a lens that sees as the game does. */
    public double least() {
        return Math.min(1, 1 / lens.further());
    }
}
