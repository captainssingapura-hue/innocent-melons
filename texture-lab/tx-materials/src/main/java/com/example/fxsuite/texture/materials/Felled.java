package com.example.fxsuite.texture.materials;

import java.util.Random;

/**
 * One tree as its wood shows it, within what its species allows: the same number is the same tree. Lengths are
 * centimetres.
 *
 * @param girth   how far out from its pith its wood reaches
 * @param sapwood how much of that, outermost, is sapwood
 * @param astray  how far its pith wanders from a straight line
 * @param wanders over how long a run it wanders so
 * @param phase   where in its wandering and in the unevenness of its rings it begins
 * @param deep    how deep its colour is within its species' range, from nothing to one
 */
public record Felled(double girth, double sapwood, double astray, double wanders, double phase, double deep) {

    /** The tree of this number. */
    public Felled(final long number) {
        this(new Random(number * 7919 + 17).doubles(6).toArray());
    }

    private Felled(final double[] drawn) {
        this(30 + 16 * drawn[0], 2 + 2.5 * drawn[1], 0.5 + 2 * drawn[2], 90 + 70 * drawn[3], 6.28 * drawn[4],
                drawn[5]);
    }
}
