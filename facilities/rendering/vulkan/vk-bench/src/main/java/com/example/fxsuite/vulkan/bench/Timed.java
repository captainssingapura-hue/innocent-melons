package com.example.fxsuite.vulkan.bench;

import melons.innocent.core.gauges.Gauge;
import melons.innocent.core.gauges.Gauges;

import java.util.concurrent.locks.LockSupport;

/**
 * How a walk's pictures are paced. Unless told, a picture follows the last as soon as the screen takes it. Told a
 * rate, {@code -Dbench.rate=30}, a picture begins every so often and no sooner, so a scene too heavy for the screen's
 * own rate is shown evenly at a lower one and not now at one and now at the other; a picture that overruns its turn
 * begins the count afresh. The run is stepped as it always is, so a walk goes as fast over the ground at any rate.
 * Gauged: how often a picture begins, and what it waited to keep its rate.
 */
final class Timed {

    /** The pictures' name for their task among the walk's gauges. */
    static final String TASK = "A picture";
    /** How often a picture begins, as its gauge says it. */
    static final String EVERY = "%4$s a second, every %1$s ms (%2$s at most)";
    static final String BETWEEN = "from one to the next";

    private static final double MILLION = 1e6;
    private static final double BILLION = 1e9;
    /** How long before its turn a wait stops sleeping and watches the clock, in nanoseconds. */
    private static final long WATCHED = 2_000_000;

    private final long turn = turn();
    private final Gauge every;
    private final Gauge waiting;
    private long next;
    private long last;

    /** Pacing gauged among {@code gauges}. */
    Timed(final Gauges gauges) {
        this.every = gauges.task(TASK).gauge(BETWEEN, EVERY);
        this.waiting = gauges.task(TASK).gauge("waited to keep its rate", "waited %1$s ms to keep its rate");
    }

    /** How long a picture's turn is, in nanoseconds; nothing, where no rate is told. */
    private long turn() {
        final double rate = Double.parseDouble(System.getProperty("bench.rate", "0"));
        return rate > 0 ? Math.round(BILLION / rate) : 0;
    }

    /** Waits for the next picture's turn, where a rate is told; the moment it then is. */
    long paced() {
        final long came = System.nanoTime();
        if (turn > 0) {
            if (next == 0 || came > next + turn) {
                next = came;
            }
            while (System.nanoTime() < next) {
                final long left = next - System.nanoTime();
                if (left > WATCHED) {
                    LockSupport.parkNanos(left - WATCHED);
                } else {
                    Thread.onSpinWait();
                }
            }
            next += turn;
        }
        final long now = System.nanoTime();
        if (turn > 0) {
            waiting.fed((now - came) / MILLION);
        }
        if (last != 0) {
            every.fed((now - last) / MILLION);
        }
        last = now;
        return now;
    }
}
