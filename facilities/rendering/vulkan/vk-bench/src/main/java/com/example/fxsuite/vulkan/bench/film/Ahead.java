package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;

/**
 * A film's camera looked after, what the film is of going as its trace says: how far off it can stand all through with
 * what it looks at in sight. What is found of a moment is kept.
 */
public final class Ahead {

    private final Shots shots;
    private final Trace trace;
    private final ToDoubleFunction<Vec3> under;
    private final Map<Integer, Double> found = new HashMap<>();

    /** Seen by {@code shots}, over what is as high as {@code under} says under a point, in centimetres. */
    public Ahead(final Shots shots, final Trace trace, final ToDoubleFunction<Vec3> under) {
        this.shots = shots;
        this.trace = trace;
        this.under = under;
    }

    /** All through it. */
    public Sight sight() {
        return sight(0, trace.moments().size());
    }

    /** Just what it is {@code at} seconds on. */
    public Sight around(final double at) {
        final int middle = (int) (at / trace.apart());
        final int reach = (int) Math.ceil(2 * Sight.AROUND / trace.apart()) + 2;
        final int last = Math.clamp(middle + reach + 1L, 1, trace.moments().size());
        return sight(Math.clamp(middle - (long) reach, 0, last - 1), last);
    }

    private Sight sight(final int first, final int last) {
        final List<Double> shares = new ArrayList<>();
        final List<Integer> pieces = new ArrayList<>();
        for (int moment = first; moment < last; moment++) {
            shares.add(found.computeIfAbsent(moment, this::share));
            pieces.add(shots.now(moment * trace.apart()));
        }
        return new Sight(shares, pieces, first * trace.apart(), trace.apart()).slowly();
    }

    private double share(final int moment) {
        final double at = moment * trace.apart();
        final Trace.Moment there = trace.moments().get(moment);
        final double least = shots.least(at);
        return least >= 1 ? 1 : new Clear(under, least).share(there.middle(), shots.camera(at, there.middle(), there
                .yaw(), there.played()).eye());
    }
}
