package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Where a flown camera is to be at a moment.
 *
 * @param at    the moment, in seconds of the film
 * @param place where, across the world and along it in metres, and as many up from what is under it
 */
public record Waymark(double at, Vec3 place) {
}
