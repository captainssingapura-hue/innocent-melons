package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Where a camera is from what it goes along with.
 *
 * @param away  how far off, in metres
 * @param round to which side, in degrees: behind it, its right a quarter round, ahead of it half round
 * @param up    how far up, in degrees over the level
 */
record Station(double away, double round, double up) {

    private static final double METRE = 100;

    /** How far that is from it across the world, up and along it, in centimetres, it facing {@code yaw} degrees. */
    Vec3 from(final double yaw) {
        // round from behind by its right is against how it turns, seen from over it
        final double way = Math.toRadians(yaw + 180 - round);
        final double level = away * METRE * Math.cos(Math.toRadians(up));
        return new Vec3(Math.sin(way) * level, away * METRE * Math.sin(Math.toRadians(up)), Math.cos(way) * level);
    }
}
