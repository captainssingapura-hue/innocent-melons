package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.sim.Clock;
import melons.innocent.core.gauges.Gauge;
import melons.innocent.core.gauges.Gauges;

/**
 * A run stepped on the pictures' own thread, as a walk always was: before each picture as many steps as the time
 * since the last earned, a tenth of a second's at most, then drawn between its last two; never stepped while it is
 * read, so nothing holds it. Gauged by how long each picture's steps took and how many steps were taken a second,
 * counted by a clock kept beside the run's own, which is told the same times.
 */
final class OneThread implements Simulating {

    private static final double MILLION = 1e6;

    private final Roaming roaming;
    private final Gauge ticks;
    private final Gauge steps;
    private Clock clock = Clock.START;
    private boolean paused;
    private double blend;

    /** {@code roaming}, gauged among {@code gauges}. */
    OneThread(final Roaming roaming, final Gauges gauges) {
        this.roaming = roaming;
        this.ticks = gauges.task(TASK).gauge("ticks", "%5$s ticks a second, on the pictures' own thread");
        this.steps = gauges.task(TASK).gauge("a picture's steps", "a picture's steps %1$s ms (%2$s at most)");
    }

    @Override
    public void begun() {
        // nothing runs beside the pictures
    }

    @Override
    public double held(final double seconds) {
        if (paused) {
            return blend;
        }
        final Clock.Ticked ticked = clock.advance(seconds);
        clock = ticked.clock();
        final long began = System.nanoTime();
        blend = roaming.stepped(seconds);
        steps.fed((System.nanoTime() - began) / MILLION);
        ticks.fed(ticked.steps());
        return blend;
    }

    @Override
    public void paused(final boolean paused) {
        this.paused = paused;
    }

    @Override
    public void once() {
        blend = roaming.stepped(Clock.STEP);
    }

    @Override
    public Held hold() {
        return new Unheld();
    }

    @Override
    public boolean over() {
        return roaming.over();
    }

    @Override
    public void checked() {
        // whatever fails here fails on the pictures' own thread
    }

    @Override
    public void close() {
        // nothing to end
    }
}
