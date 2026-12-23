package com.example.fxsuite.vulkan.term;

import java.util.List;

/**
 * A picture read at a place, in an expression: one of the pictures the thing drawn wears ({@link Worn}), the
 * {@code layer}th of its own counted from nothing, read {@code across} it and {@code down} it, each from nothing at
 * its left or its top to one at its right or its foot. What a picture holds is for whoever made it: a colour, a way
 * a surface faces, or a number; each is asked for by its own name here, and the compiler keeps them apart as it
 * keeps every colour from every way.
 *
 * <p>The card reads it as coarsely as a pixel covers it, so it does not glitter far off. Java's working reads it as
 * finely as it was made, however far off it is seen.
 */
public record Pictured(int layer, Real across, Real down) {

    public Pictured {
        if (layer < 0) {
            throw new IllegalArgumentException("a thing's layers are counted from nothing: " + layer);
        }
    }

    /** The colour it has there: its red, green and blue. */
    public Colour colour() {
        return new Colour(read(Reading.COLOURED));
    }

    /**
     * The way it says there, not made one long: each of a way's three numbers is kept as a colour's red, green and
     * blue are, a half and a half of itself, so nothing is the way less by one, and one the way more by one.
     */
    public Direction facing() {
        return new Direction(new Three(read(Reading.COLOURED)).scaled(new Real(2)).less(new Three(1, 1, 1)).node());
    }

    /** The one number a picture of a single fact has there: its red. */
    public Real number() {
        return new Three(read(Reading.COLOURED)).picked(Shaped.FIRST);
    }

    /** The second number a picture of several has there: its green. */
    public Real second() {
        return new Three(read(Reading.COLOURED)).picked(Shaped.SECOND);
    }

    /** The third: its blue. */
    public Real third() {
        return new Three(read(Reading.COLOURED)).picked(Shaped.THIRD);
    }

    /** How solid it says it is there: the number kept beside its colour. */
    public Real solid() {
        return new Real(read(Reading.SOLID));
    }

    private Node read(final Reading what) {
        final Real first = new Worn().layer();
        final Real which = layer == 0 ? first : first.plus(new Real(layer));
        return new Applied(what, List.of(across.node(), down.node(), which.node()));
    }
}
