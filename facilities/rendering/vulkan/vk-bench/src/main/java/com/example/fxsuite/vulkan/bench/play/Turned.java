package com.example.fxsuite.vulkan.bench.play;

/**
 * A dial of a place's as a kept run says it was turned: set to a value, or one of its steps asked for.
 *
 * @param dial  which it is, among the place's, from nothing
 * @param asked whether one of its steps was asked for
 * @param value what it was set to, or the number of that step
 */
public record Turned(int dial, boolean asked, double value) {
}
