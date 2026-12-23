package com.example.fxsuite.vulkan.term;

/**
 * What one picture of a bake says of each point of a thing seen straight on, with nothing between the thing and the
 * view and no light on it: what the thing is there, never how it is lit. A bake holds a picture for each of those asked
 * of it, one layer after another in the order they are asked ({@link Baked}).
 */
public enum Fact {

    /** The thing's own colour there, before any light, as a screen shows it. */
    COLOUR,
    /**
     * Which way its surface faces there, relative to the view: how much across it to the right, how much up it and how
     * much out of it toward whoever looks, each kept a half and a half of itself.
     */
    FACING,
    /** Four numbers of its shape there, each a share ({@link Share}). */
    RELIEF,
    /**
     * How high what stands about the point hides whatever is beyond it, to the right along the plane, up it, to the
     * left and down it ({@link Toward}): what keeps the sun from it, wherever the sun stands.
     */
    HORIZON
}
