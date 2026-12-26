package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The sun or the moon as it is seen in the sky: the way to it from anywhere, its colour, how much of its face is
 * lit, from nothing to one, and the way to whatever lights it, which says which side the lit part is on. The sun
 * is all lit, from itself.
 */
public record Orb(Vec3 toward, Vec3 colour, double lit, Vec3 litFrom) {
}
