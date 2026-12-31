package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.motion.Carried;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * What may take a flight's figure onto its feet: asked at each step, before the flight flies it, whether the step
 * is taken on foot and where that leaves the figure. While it answers, the flight does not fly; when it answers
 * nothing, the flight flies the step as it always did. A flight that nothing grounds is always answered nothing.
 */
public interface Grounding {

    /** Where the figure is after a step {@code told} taken on foot from {@code before}; nothing, if it flies it. */
    Optional<Aloft> walked(Aloft before, Step told, double seconds);

    /**
     * The figure was carried along by what it is on since its last step: all that is kept of where it is goes along.
     */
    default void carried(final Carried by) {
    }

    /** All it keeps of a run set aside, for another to begin; what this gives puts it back, that one over. */
    default Runnable aside() {
        return () -> { };
    }

    /** Whether the figure is on its feet now. */
    boolean afoot();

    /**
     * How much higher the ground is so far across and along than under the figure, in centimetres, for each foot to
     * be set on its own ground: nothing, where it is level or there is none within a step.
     */
    double rise(double across, double along);

    /** How far it has walked in all, in centimetres: what its stride is drawn by. */
    double strode();

    /** How big the figure is, of its full size, where what grounds it says: for it to be drawn so. */
    default OptionalDouble size() {
        return OptionalDouble.empty();
    }

    /**
     * The figure as it is drawn {@code blend} of the way between its last two steps, where what grounds it has a
     * figure of its own; its head left out where it is {@code headless}, for a view from its own eyes.
     */
    default Optional<List<Courier.Placed>> drawn(final double blend, final boolean headless) {
        return Optional.empty();
    }

    /** Where that figure's eyes are, where it has one of its own. */
    default Optional<Vec3> eyes(final double blend) {
        return Optional.empty();
    }

    /** How high over its feet that figure is looked at from behind, where it has one of its own. */
    default OptionalDouble head() {
        return OptionalDouble.empty();
    }

    /**
     * It as it stands now, for a picture drawn while the steps after it are taken on another thread: a value those
     * steps do not change, saying whether the figure is afoot, how far it has walked and how high the ground is under
     * it, and never stepped. Nothing, where it cannot be had so: a flight it grounds is then read while held still.
     */
    default Optional<Grounding> still() {
        return Optional.empty();
    }

    /** What its keys are, besides the flight's, for the walk's window to list. */
    default List<String> keys() {
        return List.of();
    }

    /** How its figure rests, where it does: for a figure that draws itself to hold itself so. */
    default Optional<Reposed> reposed() {
        return Optional.empty();
    }

    /**
     * How its figure's head is held, where it says: the view from the figure's own eyes is then taken from that. Not
     * said, the view is from its eyes, looking the way the figure faces.
     */
    default Optional<Gaze> gaze(final double blend) {
        return Optional.empty();
    }
}
