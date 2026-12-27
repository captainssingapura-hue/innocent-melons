package melons.innocent.demos.roads.ride;

import melons.innocent.core.gauges.Gauge;
import melons.innocent.core.gauges.Gauges;
import melons.innocent.sound.core.Block;

/**
 * The ride's sound gauged among the walk's gauges, as the task "Sound": how long a step of it takes to make, mix and
 * hand on; how long what waits to be heard lasts, where it goes to the speakers; and how many times that ran dry while
 * it was heard. Fed on whatever thread steps the ride.
 */
final class Heard {

    private static final double MILLION = 1e6;
    private static final double THOUSAND = 1e3;

    private final Gauge step;
    private final Gauge inHand;
    private final Gauge dry;
    private long dried;

    /** Gauged among {@code gauges}. */
    Heard(final Gauges gauges) {
        this.step = gauges.task("Sound").gauge("a step", "a step %1$s ms (%2$s at most)");
        this.inHand = gauges.task("Sound").gauge("in hand", "%1$s ms in hand (%2$s at most)");
        this.dry = gauges.task("Sound").gauge("ran dry", "ran dry %3$s times");
    }

    /** A step of {@code sounding}'s, {@code block}, made in {@code nanos} thousand-millionths of a second. */
    void fed(final long nanos, final Sounding sounding, final Block block) {
        step.fed(nanos / MILLION);
        if (sounding.paced()) {
            inHand.fed(sounding.waiting() * THOUSAND / ((double) block.size() * Ridable.RATE));
            final long now = sounding.dry();
            dry.fed(now - dried);
            dried = now;
        }
    }
}
