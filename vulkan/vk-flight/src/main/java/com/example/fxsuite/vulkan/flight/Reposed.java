package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.space.Mat4;

/**
 * A figure at rest, as whatever draws it is told: whether it lies or sits; what takes a spot of its place's own frame
 * to the world (seated, the hips at the origin on the seat, facing ahead; lying, the middle of the back at the
 * origin, the head toward ahead); and how far round from ahead it looks, in degrees, to its right.
 *
 * @param lying whether it lies; else it sits
 * @param at    its place's frame in the world
 * @param look  how far round it looks
 */
public record Reposed(boolean lying, Mat4 at, double look) {
}
