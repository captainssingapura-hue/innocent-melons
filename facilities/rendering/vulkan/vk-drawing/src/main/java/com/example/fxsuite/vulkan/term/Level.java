package com.example.fxsuite.vulkan.term;

/**
 * The world's own ways as whoever looks straight down has them, the world's ahead at the top: across is its right, up
 * its ahead, and out its up. What is kept of land seen so is worn by these, whichever way each face of what wears it
 * lies, since land never turns; so where two pieces of it meet they are lit alike.
 */
public record Level() implements Ways {

    @Override
    public Direction out() {
        return new Direction(new Three(0, 1, 0).node());
    }

    @Override
    public Direction across() {
        return new Direction(new Three(1, 0, 0).node());
    }

    @Override
    public Direction up() {
        return new Direction(new Three(0, 0, 1).node());
    }
}
