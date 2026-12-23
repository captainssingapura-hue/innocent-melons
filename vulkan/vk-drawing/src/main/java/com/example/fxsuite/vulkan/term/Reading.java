package com.example.fxsuite.vulkan.term;

import java.util.List;

/**
 * What is read of a picture at a place: done to how far across it the place is, how far down, and which layer of the
 * stack it is ({@link Worn}). What comes of it is not told by those three alone, but by what is in the pictures: in
 * the shader the stack the frame is drawn with, in Java's working the pictures the sample gives ({@link Layers}).
 */
public enum Reading implements Op {
    /** Its red, green and blue there. */
    COLOURED(3, ".rgb"),
    /** Its fourth number there, as one number: how solid it is. */
    SOLID(1, ".a");

    private static final int SOLIDITY = 3;

    private final int makes;
    private final String picked;

    Reading(final int makes, final String picked) {
        this.makes = makes;
        this.picked = picked;
    }

    @Override
    public int size(final List<Integer> of) {
        if (!of.equals(List.of(1, 1, 1))) {
            throw new IllegalArgumentException(this + " is done to three numbers, not " + of);
        }
        return makes;
    }

    /** Refused: a picture is read only where a sample gives it. */
    @Override
    public double[] worked(final List<double[]> of) {
        throw new IllegalStateException("a picture is read only where there is one to read: " + this);
    }

    @Override
    public double[] worked(final List<double[]> of, final Sample at) {
        final double[] read = at.worn().at(of.get(2)[0], of.get(0)[0], of.get(1)[0]);
        return this == SOLID ? new double[] {read[SOLIDITY]} : new double[] {read[0], read[1], read[2]};
    }

    @Override
    public String written(final List<String> of) {
        return new Worn().read(of.get(0), of.get(1), of.get(2)) + picked;
    }
}
