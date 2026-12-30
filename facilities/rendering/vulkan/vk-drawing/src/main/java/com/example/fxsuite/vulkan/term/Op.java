package com.example.fxsuite.vulkan.term;

import java.util.List;

/**
 * Something that can be done to numbers, said three ways that must agree: what shape comes of what shapes, what Java
 * makes of it, and how the shader's language writes it.
 */
public interface Op {

    /** How many numbers come of it, done to things of {@code of} numbers each; shapes it cannot be done to refused. */
    int size(List<Integer> of);

    /** What comes of it, done to {@code of}. */
    double[] worked(List<double[]> of);

    /**
     * The same, where what is given is as {@code at} says: for what goes by more than what it is done to, a picture
     * read at a place. For everything else, what is given makes no difference.
     */
    default double[] worked(final List<double[]> of, final Sample at) {
        return worked(of);
    }

    /** Its code, done to what goes by the names {@code of}. */
/**
     * Whether what comes of it is told by what it is done to alone, so that done to constants it is a constant and
     * may be worked out once beforehand. It is, unless something a frame holds tells it besides.
     */
    default boolean settled() {
        return true;
    }

    String written(List<String> of);

    /**
     * What a shader has to declare, once, before this can be written in it: the lines of a function of its own, for
     * what the shader's language has no word for. Nothing, for most.
     */
    default List<String> declared() {
        return List.of();
    }
}
