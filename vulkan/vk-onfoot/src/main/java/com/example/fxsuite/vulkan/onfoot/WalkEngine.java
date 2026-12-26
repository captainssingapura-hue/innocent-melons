package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;

import java.util.Set;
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

    /**
     * The postures of rest its figure holds, leaves of the postures' tree: seated, lying. None, unless it says so: what
     * a figure cannot hold yet is offered to nobody who goes about as it.
     */
    default Set<Leaf<?>> holds() {
        return Set.of();
    }

    /**
     * Its figure at rest as {@code rested} says, looking so far round from the way its place faces, in degrees: its
     * parts in the world, its head left out where it is {@code headless}. Nothing, unless it holds that posture and
     * is drawn as parts.
     */
    default java.util.Optional<java.util.List<com.example.fxsuite.vulkan.bench.subject.Courier.Placed>> rested(
            final Rested rested, final double look, final boolean headless) {
        return java.util.Optional.empty();
    }

    /** Where its figure's eyes are, at rest as {@code rested} says. */
    default java.util.Optional<com.example.fxsuite.vulkan.space.Vec3> restedEyes(final Rested rested) {
        return java.util.Optional.empty();
    }

    /**
     * How its figure's head is held at rest, looking {@code look} degrees round to its right: its eyes where it says
     * they are, its face ahead as its place faces and turned so far round, the crown of its head up. A figure that
     * rests otherwise says so.
     */
    default java.util.Optional<com.example.fxsuite.vulkan.flight.Gaze> restedGaze(final Rested rested,
                                                                              final double look) {
        return restedEyes(rested).map(eyes -> rested.gaze(eyes, look, false));
    }
}
