package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Turned;
import com.example.fxsuite.vulkan.bench.play.Where;

import java.util.List;
import java.util.Optional;

/**
 * A run's source, the place's dials kept beside its steps: how each stands before the first, and each time one has been
 * turned since, for a run to be played again among the same.
 */
final class Noting implements Source {

    private final Source source;
    private final Keeping keeping;
    private List<Dial> dials = List.of();
    private double[] stood = {};
    private long[] asked = {};

    /** Of {@code source}, kept by {@code keeping}. */
    Noting(final Source source, final Keeping keeping) {
        this.source = source;
        this.keeping = keeping;
    }

    /** Noting {@code dials}, once there is a place to have them, and before its first step. */
    void dials(final List<Dial> dials) {
        this.dials = List.copyOf(dials);
        this.stood = new double[dials.size()];
        this.asked = new long[dials.size()];
    }

    @Override
    public Step step(final long step, final int left) {
        for (int at = 0; at < stood.length; at++) {
            final Dial dial = dials.get(at);
            final double now = dial.value();
            if (dial.asking()) {
                final long asks = dial.asks();
                if (asks != asked[at]) {
                    keeping.turned(step, new Turned(at, true, now));
                }
                asked[at] = asks;
            } else if (step == 1 || now != stood[at]) {
                keeping.turned(step, new Turned(at, false, now));
            }
            stood[at] = now;
        }
        return source.step(step, left);
    }

    @Override
    public boolean over(final long steps) {
        return source.over(steps);
    }

    @Override
    public long length() {
        return source.length();
    }

    @Override
    public boolean ends() {
        return source.ends();
    }

    @Override
    public Optional<Where> check(final long step) {
        return source.check(step);
    }
}
