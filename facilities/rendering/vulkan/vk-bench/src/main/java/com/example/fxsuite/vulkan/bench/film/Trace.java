package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.List;

/**
 * Where what a film is of goes, all through it, at moments as far apart as each other.
 *
 * @param moments them, the first at its beginning
 * @param apart   how far apart they are, in seconds
 */
public record Trace(List<Moment> moments, double apart) {

    /**
     * One moment.
     *
     * @param middle the middle of what the film is of, in centimetres
     * @param yaw    which way it faces, in degrees
     * @param played the game's own camera
     */
    public record Moment(Vec3 middle, double yaw, Camera played) {
    }

    public Trace {
        moments = List.copyOf(moments);
        if (moments.isEmpty()) {
            throw new IllegalArgumentException("what a film is of is somewhere");
        }
    }

    /** Where the middle of it is {@code at} seconds on. */
    public Vec3 middle(final double at) {
        final double on = Math.clamp(at / apart, 0, moments.size() - 1.0);
        final int from = Math.min((int) on, Math.max(0, moments.size() - 2));
        final Vec3 was = moments.get(from).middle();
        return was.plus(moments.get(Math.min(from + 1, moments.size() - 1)).middle().minus(was).times(on - from));
    }

    /** The moment nearest {@code at} seconds. */
    public Moment moment(final double at) {
        return moments.get(Math.clamp(Math.round(at / apart), 0, moments.size() - 1));
    }
}
