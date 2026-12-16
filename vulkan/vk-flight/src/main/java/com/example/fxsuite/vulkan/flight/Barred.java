package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * What keeps a flight out of somewhere: asked at each step where the feet may go, given where they were and where
 * the step would take them. A flight barred by nothing is told the place it asked for.
 */
public interface Barred {

    /** Where the feet may be after a step from {@code from} that would take them to {@code to}. */
    Vec3 allowed(Vec3 from, Vec3 to);

    /**
     * How far a small ball may go from {@code from} straight to {@code to} before it meets something, of the way, one
     * being all of it: for the camera, kept this side of what stands between it and the figure. All of it, of most.
     */
    default double clear(final Vec3 from, final Vec3 to) {
        return 1;
    }
}
