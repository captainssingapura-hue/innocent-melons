package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.bench.play.Step;

import java.util.Optional;

/** Nothing takes the figure onto its feet: every step is flown. */
record Ungrounded() implements Grounding {

    @Override
    public Optional<Aloft> walked(final Aloft before, final Step told, final double seconds) {
        return Optional.empty();
    }

    @Override
    public boolean afoot() {
        return false;
    }

    @Override
    public double rise(final double across, final double along) {
        return 0;
    }

    @Override
    public double strode() {
        return 0;
    }

    @Override
    public Optional<Grounding> still() {
        return Optional.of(this);
    }
}
