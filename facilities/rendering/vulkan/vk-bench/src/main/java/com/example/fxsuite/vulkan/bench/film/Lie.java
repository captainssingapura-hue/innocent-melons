package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.function.ToDoubleFunction;

/**
 * How the land lies where a film's camera goes, in centimetres.
 *
 * @param ground how high whatever lies under a point is, the ground or the water over it
 * @param tops   how high what stands there reaches, its trees with it: what a camera is flown over and sees past
 */
public record Lie(ToDoubleFunction<Vec3> ground, ToDoubleFunction<Vec3> tops) {

    /** Land with nothing standing on it. */
    public Lie(final ToDoubleFunction<Vec3> ground) {
        this(ground, ground);
    }
}
