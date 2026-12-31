package melons.innocent.core.onboard;

/**
 * An aeroplane on its wheels flown by hand, much helped: made faster it runs along the ground, slower it is braked,
 * asked to turn it is steered, and asked to climb it lifts, once it is fast enough to fly.
 *
 * @param of what is known of it
 */
record ByHand(Figures of) {

    /** How far its nose is up as it runs, and to lift, in radians. */
    private static final double RUNS = Math.toRadians(3);
    private static final double LIFTS = Math.toRadians(8);
    /** How many times as fast as it would only just fly it is let lift. */
    private static final double OFF = 1.05;
    /** How fast it is turned, in radians a second, and how hard to the side at the most, in metres a second twice. */
    private static final double TURNS = 0.5;
    private static final double ASIDE = 2;
    private static final double FLAPS = 0.5;
    /** Slower than this it is still held where it is to wait, in metres a second. */
    private static final double WAITS = 2;
    /** How hard it is braked. */
    private static final double BRAKES = 0.7;

    /** How it is to go, moved so, its power's lever so far on. */
    Rolling rolling(final Moved moved, final Readings now, final double lever) {
        final double round = Math.clamp(moved.roll() + moved.yaw(), -1, 1) * Math.min(TURNS, ASIDE / Math.max(1, now
                .over()));
        final boolean lifts = moved.pitch() > 0 && now.speed() > OFF * of.stalls(FLAPS);
        final double pitch = now.speed() < of.speeds().lands() / 2 ? of.stands() : Math.min(RUNS, of.stands());
        // held back till it may roll
        final boolean waits = lever > 0 && !now.ready() && now.over() < WAITS;
        return new Rolling(lifts ? Math.max(LIFTS, of.stands()) : pitch, round, lever, FLAPS, moved.power() < 0 &&
                lever == 0 || lever == 0 && now.over() < 1 ? BRAKES : waits ? 1 : 0);
    }
}
