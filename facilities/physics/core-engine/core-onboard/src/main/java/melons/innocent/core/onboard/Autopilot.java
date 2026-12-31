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
    /** How much slower than it is to go, in metres a second, it is before it gives up any climbing for that. */
    private static final double UNDER = 1;
    /** Climbing, how much faster than that it goes at the most, as a share of how fast it climbs best. */
    private static final double HURRIED = 0.04;
    /** Of what its engines have to spare, how much goes into climbing; and how near safe it is to be going for that. */
    private static final double SPARED = 0.5;
    private static final double NEARLY = 0.88;
    /** It is reckoned to lean no further than has this for its cosine. */
    private static final double MOST = 0.4;
    /** How many times as fast as it stalls it is to go for its flaps to be up, and for them to be down. */
    private static final double UP = 1.45;
    private static final double DOWN = 1.15;
    /** Slow, it has them no further down than this but to come in. */
    private static final double HALF = 0.5;

    /** How it is to go, going as {@code now}, for what is {@code held}: over the ground, whatever the wind. */
    public Wanted wanted(final Held held, final Readings now) {
        return wanted(held, now, ROUND * held.off(now.track()));
    }

    /** How it is to go for its height and speed, turning to the right so fast. */
    Wanted wanted(final Held asked, final Readings now, final double turns) {
        final Held held = new Held(asked.heading(), asked.high(), of.sensibly(asked.speed(), now));
        final double most = of.flown().banks();
        final double bank = Math.clamp(Math.atan(now.fast() * turns / G), -most, most);
        // down no sooner than it has slowed down for them; and half down, up no sooner than it is fast enough without
        final double flaps = Math.max(flaps(Math.max(held.speed(), now.speed())), Math.min(HALF, flaps(now.speed())));
        final double rises = Math.clamp(RISES * (held.high() - now.high()), -of.flown().sinks(), of.flown().climbs());
        // climbing, all the power it has goes into that: what is too much makes it faster, and that lets it climb more
        return new Wanted(bank, kept(rises, held.speed(), now, flaps), held.speed() + hurried(rises), flaps);
    }

    /**
     * How much faster it is to go, asked to rise so: what lets it climb as fast as that and no slower than it is to;
     * and not far from how fast it climbs best.
     */
    double hurried(final double rises) {
        return Math.clamp(rises / GIVES_UP - UNDER, 0, HURRIED * of.speeds().climbs());
    }

    /** How far its flaps are to be down for it to go so fast, from nought to one. */
    double flaps(final double speed) {
        return Math.clamp((UP - speed / of.speeds().stalls()) / (UP - DOWN), 0, 1);
    }

    /**
     * How fast it is to go up, asked to rise so and to go at {@code speed}: no faster than leaves it fast enough to
     * fly, leaning as it does. Fast enough for that and not yet as fast as it climbs, it does so with some of what its
     * engines have to spare, and gets faster with the rest; nearly fast enough, it stays level and gets faster.
     */
    double kept(final double rises, final double speed, final Readings now, final double flaps) {
        final double safe = SAFE * of.stalls(flaps) / Math.sqrt(Math.max(MOST, Math.cos(now.bank())));
        final double slowest = Math.max(safe, Math.min(speed, of.speeds().climbs()) - UNDER);
        final double spares = now.speed() > NEARLY * safe ? SPARED * of.spares(now) : 0;
        final double gives = GIVES_UP * (now.speed() - slowest);
        return Math.min(rises, spares > 0 ? Math.max(gives, Math.clamp(GIVES_UP * (now.speed() - safe), 0, spares))
                : gives);
    }
}
