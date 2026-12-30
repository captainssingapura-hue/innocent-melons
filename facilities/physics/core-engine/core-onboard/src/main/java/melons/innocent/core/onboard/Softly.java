package melons.innocent.core.onboard;

/**
 * How an aeroplane is let down the last few metres onto its wheels: ever slower the nearer the ground, and pointed
 * along where it goes only as it touches.
 *
 * @param fast how fast it goes through the air: the faster, the slower it answers and the sooner it is let down
 */
record Softly(double fast) {

    /** How softly, in seconds; and how fast it may come down as it touches, in metres a second. */
    private static final double SOFTLY = 2.6;
    private static final double TOUCHES = 0.5;
    /** From how high it loses its speed, in metres. */
    private static final double SLOWS = 3;
    /** How low its nose is turned to where it goes. */
    private static final double ALONG = 1.8;
    /** How long it takes to come to sink as it is to, in seconds. */
    private static final double LAGS = 1.1;
    /** How fast one goes that is let down so, in metres a second. */
    private static final double AS = 34;

    /** How many times as slowly it answers. */
    private double slower() {
        return Math.max(1, fast / AS);
    }

    /** From how high it begins to be let down, in seconds at the rate it sinks. */
    double from(final double flares) {
        return flares * Math.sqrt(slower());
    }

    /** How fast it may go up at the least, so far over what comes up at {@code rises}, climbing as it does. */
    double climbs(final double far, final double rises, final double climbs) {
        final double softly = rises - Math.max(TOUCHES, (far + LAGS * slower() * climbs) / SOFTLY /
                Math.sqrt(slower()));
        // what answers slowly is asked for more than that while it sinks faster
        return softly + (slower() - 1) * Math.max(0, softly - climbs);
    }

    /** How much of the speed it comes in at it is to have so far over the ground: less than it flies at, to come down.
     * */
    double slowed(final double far) {
        return Math.clamp(0.4 + far / SLOWS, 0.4, 1);
    }

    /** {@code wanted}, pointed along {@code way} where it is about to touch, so far over it. */
    Wanted pointed(final Wanted wanted, final double far, final double way) {
        return far < ALONG ? wanted.pointing(way) : wanted;
    }

    /** Whether it is about to. */
    boolean touches(final double far) {
        return far < ALONG;
    }
}
