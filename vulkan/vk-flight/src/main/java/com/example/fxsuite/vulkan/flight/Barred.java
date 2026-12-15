package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * What keeps a flight out of somewhere: asked at each step where the feet may go, given where they were and where
 * the step would take them. A flight barred by nothing is told the place it asked for.
 */
public interface Barred {

    /** Where the feet may be after a step from {@code from} that would take them to {@code to}. */
    Vec3 allowed(Vec3 from, Vec3 to);
}
