package melons.innocent.core.onboard;

/**
 * What holds an aeroplane's heading, height and speed: from those, how it is to lean and climb just now. It never has
 * it climb so that it would become too slow to fly.
 *
 * @param of what it knows of the aeroplane
 */
public record Autopilot(Figures of) {

    private static final double G = 9.81;
    /** How quickly it comes round to its heading, and to its height, a second. */
    private static final double ROUND = 0.3;
    private static final double RISES = 0.25;
    /** How many metres a second less it climbs for each it is too slow, and how far over a stall it is kept. */
    private static final double GIVES_UP = 1.5;
    private static final double SAFE = 1.2;
    /** How much faster it is to go for each share of the most it climbs, in metres a second. */
    private static final double HURRIED = 3;
    /** It is reckoned to lean no further than has this for its cosine. */
    private static final double MOST = 0.4;
    /** How many times as fast as it stalls it is to go for its flaps to be up, and for them to be down. */
    private static final double UP = 1.45;
    private static final double DOWN = 1.15;

    /** How it is to go, going as {@code now}, for what is {@code held}: over the ground, whatever the wind. */
    public Wanted wanted(final Held held, final Readings now) {
        return wanted(held, now, ROUND * held.off(now.track()));
    }

    /** How it is to go for its height and speed, turning to the right so fast. */
    Wanted wanted(final Held held, final Readings now, final double turns) {
        final double most = of.flown().banks();
        final double bank = Math.clamp(Math.atan(now.fast() * turns / G), -most, most);
        final double flaps = flaps(held.speed());
        final double rises = Math.clamp(RISES * (held.high() - now.high()), -of.flown().sinks(), of.flown().climbs());
        // climbing, all the power it has goes into that: what is too much makes it faster, and that lets it climb more
        return new Wanted(bank, kept(rises, held.speed(), now, flaps), held.speed() + HURRIED * Math.max(0, rises / of
                .flown().climbs()), flaps);
    }

    /** How far its flaps are to be down for it to go so fast, from nought to one. */
    double flaps(final double speed) {
        return Math.clamp((UP - speed / of.speeds().stalls()) / (UP - DOWN), 0, 1);
    }

    /**
     * How fast it is to go up, asked to rise so and to go at {@code speed}: no faster than leaves it fast enough to
     * fly, leaning as it does.
     */
    double kept(final double rises, final double speed, final Readings now, final double flaps) {
        final double slowest = Math.max(SAFE * of.stalls(flaps) / Math.sqrt(Math.max(MOST, Math.cos(now.bank()))), Math
                .min(speed, of.speeds().climbs()) - 1);
        return Math.min(rises, GIVES_UP * (now.speed() - slowest));
    }
}
