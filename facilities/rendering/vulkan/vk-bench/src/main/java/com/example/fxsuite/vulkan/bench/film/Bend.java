package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A way from one place to another, its speed known at both.
 *
 * @param from  where it begins
 * @param first how fast it goes there, a second
 * @param to    where it ends
 * @param last  how fast it goes there
 * @param lasts how many seconds it takes
 */
record Bend(Vec3 from, Vec3 first, Vec3 to, Vec3 last, double lasts) {

    /** Where it is {@code share} of the time on. */
    Vec3 at(final double share) {
        final double twice = share * share;
        final double thrice = twice * share;
        return from.times(2 * thrice - 3 * twice + 1).plus(first.times((thrice - 2 * twice + share) * lasts)).plus(to
                .times(3 * twice - 2 * thrice)).plus(last.times((thrice - twice) * lasts));
    }
}
