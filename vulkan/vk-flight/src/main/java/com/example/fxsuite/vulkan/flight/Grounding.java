package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.bench.play.Step;

import java.util.Optional;

/**
 * What may take a flight's figure onto its feet: asked at each step, before the flight flies it, whether the step
 * is taken on foot and where that leaves the figure. While it answers, the flight does not fly; when it answers
 * nothing, the flight flies the step as it always did. A flight that nothing grounds is always answered nothing.
 */
public interface Grounding {

    /** Where the figure is after a step {@code told} taken on foot from {@code before}; nothing, if it flies it. */
    Optional<Aloft> walked(Aloft before, Step told, double seconds);

    /** Whether the figure is on its feet now. */
    boolean afoot();

    /**
     * How much higher the ground is so far across and along than under the figure, in centimetres, for each foot to
     * be set on its own ground: nothing, where it is level or there is none within a step.
     */
    double rise(double across, double along);

    /** How far it has walked in all, in centimetres: what its stride is drawn by. */
    double strode();
}
