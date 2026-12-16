package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.flight.Grounding;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.subworld.Walkable;

import java.util.List;
import java.util.Optional;

/**
 * An engine that has charge of a figure off its jets, as one of several a walk may be moved by ({@link Engines}): it
 * takes the steps a flight does not fly, and says what it is called, how the figure is going and what it is doing.
 * One that takes over from another, or whose figure has been set down somewhere, is told to drop it, and has it fall
 * from where it is onto whatever is under it.
 */
public interface WalkEngine extends Grounding {

    /** What it is called, for a list to choose from. */
    String name();

    /** How the figure is going. */
    Doing doing();

    /** The figure's jets are off from now on, and it falls from where it next is, whatever it was doing. */
    void dropped();

    /** Another has charge of the figure from now on: it is as one whose figure is on its jets. */
    void left();

    /** A full jump straight up from a stand leaves the ground at {@code speed} centimetres a second from now on. */
    void jumping(double speed);

    /**
     * The boxes the figure fills where it is now, for whatever might come into it; nothing, of a figure that is the one
     * its setting has.
     */
    default Optional<List<Bounds>> bodies() {
        return Optional.empty();
    }

    /** The surface that bears the figure now, or that it is coming onto; nothing, in the air. */
    default Optional<Walkable> bearer() {
        return Optional.empty();
    }

    /** What the figure is doing, said in a line or two. */
    String said();
}
