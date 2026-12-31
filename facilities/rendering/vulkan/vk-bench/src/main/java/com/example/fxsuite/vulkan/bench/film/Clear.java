package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.function.ToDoubleFunction;

/**
 * How much of the way to a camera is clear of the land, going out from what it looks at.
 *
 * @param under how high whatever lies under a point is, in centimetres
 * @param least the least share of the way it says, clear or not
 */
public record Clear(ToDoubleFunction<Vec3> under, double least) {

    /** How far on from each point looked at the next is, in centimetres, or more: so many of them at the most. */
    private static final double APART = 200;
    private static final int MOST = 300;
    /** How far over the land the way must be: a share of how far out it is, to so many centimetres at the most. */
    private static final double OVER = 0.04;
    private static final double OVER_MOST = 1500;
    /** How much short of what is in the way a camera stays. */
    private static final double SHORT = 0.95;

    /** The share of the way from {@code head} to {@code eye} that is clear, all of it being one. */
    public double share(final Vec3 head, final Vec3 eye) {
        final Vec3 way = eye.minus(head);
        final double length = way.length();
        final int points = (int) Math.min(MOST, Math.ceil(length / APART));
        for (int point = 1; point <= points; point++) {
            final double share = (double) point / points;
            final Vec3 at = head.plus(way.times(share));
            if (at.y() < under.applyAsDouble(at) + Math.min(OVER_MOST, OVER * share * length)) {
                return Math.max(least, SHORT * (point - 1) / points);
            }
        }
        return 1;
    }
}
