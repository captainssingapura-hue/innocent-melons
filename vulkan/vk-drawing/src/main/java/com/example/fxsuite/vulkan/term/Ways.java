package com.example.fxsuite.vulkan.term;

/**
 * Three ways one long and square to each other that something kept relative to them is said by: a picture taken of a
 * thing straight on says of each point how much of it lies across, up and out ({@link Baked#facing}), and whoever wears
 * it says which ways of the world those are. They are a surface's own, which turn and tilt as it does ({@link Upon});
 * or the world's, for what was looked at straight down and never turns ({@link Level}).
 */
public interface Ways {

    /** Out, toward whoever looked; one long. */
    Direction out();

    /** To the right of whoever looked; one long. */
    Direction across();

    /** Up, as whoever looked had it; one long. */
    Direction up();

    /**
     * {@code read}, a way said by how much of it lies across, how much up and how much out, as a way of the world's; as
     * long as it was.
     */
    default Direction facing(final Direction read) {
        final Three said = new Three(read.node());
        return new Direction(new Three(across().node()).scaled(said.picked(Shaped.FIRST))
                .plus(new Three(up().node()).scaled(said.picked(Shaped.SECOND)))
                .plus(new Three(out().node()).scaled(said.picked(Shaped.THIRD))).node());
    }
}
