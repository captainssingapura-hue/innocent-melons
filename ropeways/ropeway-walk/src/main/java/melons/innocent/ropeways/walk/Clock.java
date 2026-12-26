package melons.innocent.ropeways.walk;

/**
 * How long a ropeway has run, counted up by the walk's own ticks: all there is to say of where its carriers are. The
 * one thing of a ropeway that changes, kept by whoever stands it beside a walk and read by what draws it.
 */
public final class Clock {

    private volatile double seconds;
    private int ticks;

    /** So many {@code more} seconds on. */
    void on(final double more) {
        seconds += more;
        ticks++;
    }

    /** How many times it has been put on. */
    int ticks() {
        return ticks;
    }

    /** How many seconds it has run. */
    double seconds() {
        return seconds;
    }
}
