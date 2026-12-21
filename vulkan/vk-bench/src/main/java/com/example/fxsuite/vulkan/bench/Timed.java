package com.example.fxsuite.vulkan.bench;

import java.util.Locale;
import java.util.concurrent.locks.LockSupport;

/**
 * How a walk's pictures are paced, and where a picture's time goes: so that slow drawing and slow simulation can be
 * told apart. Unless told, a picture follows the last as soon as the screen takes it. Told a rate,
 * {@code -Dbench.rate=30}, a picture begins every so often and no sooner, so a scene too heavy for the screen's own
 * rate is shown evenly at a lower one and not now at one and now at the other; a picture that overruns its turn
 * begins the count afresh. The simulation is stepped as it always is, as many steps as the time gone holds, so a
 * walk goes as fast over the ground at any rate.
 *
 * <p>It times each picture in three: the simulation's steps; all the rest of making and showing it, which is the
 * drawing, the card and the wait for the screen together; and what it waited to keep its rate. Each is said evened
 * over the pictures since it was last said, with the longest stretch of steps among them.
 */
final class Timed {

    private static final double MILLION = 1e6;
    private static final double BILLION = 1e9;
    /** How long before its turn a wait stops sleeping and watches the clock, in nanoseconds. */
    private static final long WATCHED = 2_000_000;

    private final long turn = turn();
    private long next;
    private long stepped;
    private double stepping;
    private double longest;
    private double rest;
    private double waiting;
    private int pictures;

    /** How long a picture's turn is, in nanoseconds; nothing, where no rate is told. */
    private long turn() {
        final double rate = Double.parseDouble(System.getProperty("bench.rate", "0"));
        return rate > 0 ? Math.round(BILLION / rate) : 0;
    }

    /** Waits for the next picture's turn, where a rate is told; the moment it then is. */
    long paced() {
        final long came = System.nanoTime();
        if (stepped != 0) {
            rest += (came - stepped) / MILLION;
        }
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
        waiting += (now - came) / MILLION;
        return now;
    }

    /** {@code roaming} stepped through {@code seconds}, its own view steadied or not; how far into its next step. */
    double stepped(final Roaming roaming, final boolean steady, final double seconds) {
        roaming.steadied(steady);
        final long began = System.nanoTime();
        final double blend = roaming.stepped(seconds);
        stepped = System.nanoTime();
        final double took = (stepped - began) / MILLION;
        stepping += took;
        longest = Math.max(longest, took);
        pictures++;
        return blend;
    }

    /** Where a picture's time has gone since this was last said, in words. */
    String said() {
        final int over = Math.max(1, pictures);
        final String said = String.format(Locale.ROOT, "A picture's time: the steps %.2f ms (%.2f at most), the "
                + "drawing and the screen %.1f ms%s", stepping / over, longest, rest / over, turn > 0
                ? String.format(Locale.ROOT, ", waited %.1f ms to keep %.0f a second", waiting / over, BILLION / turn)
                : "");
        stepping = 0;
        longest = 0;
        rest = 0;
        waiting = 0;
        pictures = 0;
        return said;
    }
}
