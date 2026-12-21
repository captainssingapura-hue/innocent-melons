package com.example.fxsuite.vulkan.bench;

import melons.innocent.core.gauges.Gauge;

/**
 * A hold as one thread takes and lets it, how long it held the run each time fed to a gauge: of the pictures' own
 * thread alone, which is the one that uses it.
 */
final class Gauged implements Held {

    private static final double MILLION = 1e6;

    private final Held hold;
    private final Gauge holding;
    private long since = -1;

    /** {@code hold}, each holding of it fed to {@code holding}, in thousandths of a second. */
    Gauged(final Held hold, final Gauge holding) {
        this.hold = hold;
        this.holding = holding;
    }

    @Override
    public void held() {
        if (since < 0) {
            hold.held();
            since = System.nanoTime();
        }
    }

    @Override
    public void let() {
        if (since >= 0) {
            hold.let();
            holding.fed((System.nanoTime() - since) / MILLION);
            since = -1;
        }
    }
}
