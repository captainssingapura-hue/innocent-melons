package com.example.fxsuite.vulkan.bench;

import java.time.Duration;

/**
 * The wall clock a run's ticks are paced by, in thousand-millionths of a second: the machine's own, unless a test
 * hands another. Waiting for a moment sleeps until a little before it and then watches the clock, so a tick begins
 * on its turn and no thread spins for long.
 */
interface Wall {

    /** The moment it is now. */
    long now();

    /** Returns at {@code moment}, or at once where it is past. */
    void waited(long moment);

    /**
     * The machine's own clock. It sleeps by {@link Thread#sleep}, which on this machine wakes within a millisecond
     * or so while a desk is open, the system's timer being made fine then; on the system's own coarse beat it woke as
     * much as a sixtieth of a second late, which left ticks six thousandths of a second late on average at thirty
     * pictures a second.
     */
    record Machine() implements Wall {

        /** How long before a moment a wait stops sleeping and watches the clock: two milliseconds. */
        private static final long WATCHED = 2_000_000;

        @Override
        public long now() {
            return System.nanoTime();
        }

        @Override
        public void waited(final long moment) {
            final long left = moment - System.nanoTime();
            if (left > WATCHED) {
                try {
                    Thread.sleep(Duration.ofNanos(left - WATCHED));
                } catch (final InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            while (moment - System.nanoTime() > 0) {
                Thread.onSpinWait();
            }
        }
    }
}
