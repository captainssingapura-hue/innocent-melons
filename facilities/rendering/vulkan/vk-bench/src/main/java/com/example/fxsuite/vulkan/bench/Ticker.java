package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.sim.Clock;
import melons.innocent.core.gauges.Gauge;
import melons.innocent.core.gauges.Gauges;

import java.util.concurrent.atomic.AtomicReference;

/**
 * A run stepped on a thread of its own, the simulation's, a tick at a time and 120 ticks to a second of the wall
 * clock, whatever the pictures do: each tick one step of the run ({@link Clock#STEP}), taken while it holds the run
 * still ({@link Hold}). Ticks fallen behind, as when a picture held the run long, are made up at once, a tenth of a
 * second's at most, as the engine's clock always made them up; the rest is let go, and the run goes slow for a
 * moment. How far into the next tick the wall clock is, read while the run is held, is how far on a picture is drawn.
 *
 * <p>It ends when the run is over, when it is closed, or when a tick fails, whatever fails it then being thrown on the
 * pictures' thread at its next picture ({@link #checked}). Gauged: how long a tick takes, how late on its turn it
 * began, how long it waited for a picture to let the run go, and how many ticks were let go.
 */
final class Ticker implements Simulating {

    private static final double MILLION = 1e6;
    /** How long a tick is, in thousand-millionths of a second. */
    private static final double TURN = Clock.STEP * 1e9;
    /** How long at a time it waits to be let go on, paused. */
    private static final long WAITS = 5_000_000;

    private final Roaming roaming;
    private final Wall wall;
    private final Hold hold = new Hold();
    private final Gauge ticking;
    private final Gauge late;
    private final Gauge waited;
    private final Gauge gone;
    private final AtomicReference<Throwable> failed = new AtomicReference<>();
    private volatile boolean going = true;
    private volatile boolean over;
    private volatile boolean paused;
    /** When it was paused, by the wall clock. Written and read under the hold. */
    private long stopped;
    private Thread thread;
    private long began;
    /** How many ticks have had their turn, made or let go. Of the simulation's thread, and read under the hold. */
    private long ticks;
    /** When the last tick made had its turn. Written and read under the hold. */
    private long last;

    /** {@code roaming} ticked by the machine's own clock, gauged among {@code gauges}. */
    Ticker(final Roaming roaming, final Gauges gauges) {
        this(roaming, gauges, new Wall.Machine());
    }

    /** {@code roaming} ticked by {@code wall}, gauged among {@code gauges}. */
    Ticker(final Roaming roaming, final Gauges gauges, final Wall wall) {
        this.roaming = roaming;
        this.wall = wall;
        this.ticking = gauges.task(TASK).gauge("a tick", "%4$s ticks a second; a tick %1$s ms (%2$s at most)");
        this.late = gauges.task(TASK).gauge("late", "begun %1$s ms late (%2$s at most)");
        this.waited = gauges.task(TASK).gauge("waited for the picture",
                "waited %1$s ms for the picture (%2$s at most)");
        this.gone = gauges.task(TASK).gauge("ticks let go", "let %3$s ticks go");
        this.began = wall.now();
        this.last = began;
    }

    @Override
    public void begun() {
        hold.held();
        began = wall.now();
        last = began;
        hold.let();
        thread = Thread.ofPlatform().name("the simulation").start(this::ticking);
    }

    /** Tick after tick, until it is over, closed, or failed. */
    private void ticking() {
        try {
            while (going && !over) {
                ticked();
            }
        } catch (final RuntimeException | Error failure) {
            failed.set(failure);
        } finally {
            over = true;
        }
    }

    /** The next tick's turn waited for, and then every tick owed made: one, unless it has fallen behind. */
    void ticked() {
        if (paused) {
            wall.waited(wall.now() + WAITS);
            return;
        }
        wall.waited(turn(ticks + 1));
        long owed = (long) Math.floor((wall.now() - turn(ticks + 1)) / TURN) + 1;
        if (owed > Clock.MOST) {
            gone.fed(owed - Clock.MOST);
            ticks += owed - Clock.MOST;
            owed = Clock.MOST;
        }
        for (long one = 0; one < owed && going && !over && !paused; one++) {
            made(turn(ticks + 1));
        }
    }

    /** One tick, whose turn was {@code turn}: the run held, stepped one step, and let go. */
    private void made(final long turn) {
        final long asked = wall.now();
        late.fed((asked - turn) / MILLION);
        hold.held();
        try {
            if (paused) {
                return;
            }
            final long holding = wall.now();
            waited.fed((holding - asked) / MILLION);
            roaming.stepped(Clock.STEP);
            ticking.fed((wall.now() - holding) / MILLION);
            ticks++;
            last = turn;
            over = roaming.over();
        } finally {
            hold.let();
        }
    }

    /** When the tick numbered {@code tick} has its turn, the first being 1. */
    private long turn(final long tick) {
        return began + Math.round(tick * TURN);
    }

    /** How far into the tick after the last made the wall clock is, nought to one: to be read while the run is held. */
    double blend() {
        return Math.clamp(((paused ? stopped : wall.now()) - last) / TURN, 0, 1);
    }

    @Override
    public double held(final double seconds) {
        hold.held();
        return blend();
    }

    /** Every tick's turn after a pause is as much later as that was long. */
    @Override
    public void paused(final boolean now) {
        if (now == paused) {
            return;
        }
        hold.held();
        if (now) {
            stopped = wall.now();
        } else {
            final long meanwhile = wall.now() - stopped;
            began += meanwhile;
            last += meanwhile;
        }
        paused = now;
        hold.let();
    }

    /** Beside the ticks: none of them has its turn sooner or later for it. */
    @Override
    public void once() {
        hold.held();
        try {
            roaming.stepped(Clock.STEP);
        } finally {
            hold.let();
        }
    }

    @Override
    public Held hold() {
        return hold;
    }

    @Override
    public boolean over() {
        return over;
    }

    /** How many ticks have had their turn, made or let go. */
    long ticks() {
        return ticks;
    }

    @Override
    public void checked() {
        final Throwable failure = failed.get();
        if (failure instanceof RuntimeException thrown) {
            throw thrown;
        }
        if (failure instanceof Error thrown) {
            throw thrown;
        }
    }

    @Override
    public void close() {
        going = false;
        hold.let();
        if (thread != null) {
            try {
                thread.join();
            } catch (final InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
