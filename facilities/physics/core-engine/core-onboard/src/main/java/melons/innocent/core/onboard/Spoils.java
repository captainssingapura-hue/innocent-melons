package melons.innocent.core.onboard;

import melons.innocent.core.flying.Controls;

/**
 * What holds an aeroplane back for it beside its brakes. Its spoilers, where it has any, are opened all the way as it
 * rolls fast with its power off, so that its weight comes onto its wheels and those can brake it; in the air part of
 * the way, where it goes faster than it is to with its power off already. Its jets are turned ahead as it rolls so.
 *
 * @param of what is known of it
 */
record Spoils(Figures of) {

    /** With less of its power on than this it is not to go on. */
    private static final double IDLES = 0.05;
    /** How fast it rolls for them to open, for how fast it lands, and for them to stay so. */
    private static final double FAST = 0.5;
    private static final double SLOW = 0.15;
    /** Going faster than it is to by this much they begin to open, and by so much more they are open; and how far they
     * are opened in the air at the most. */
    private static final double OVER = 3;
    private static final double MORE = 6;
    private static final double MOST = 0.35;
    /** So near to stalling they are shut, as they take some of what lifts it; and from so much less on, less open. */
    private static final double NEAR = 0.85;
    private static final double LESS = 0.3;
    /** No lower than this, in metres, and with no more of its flaps down. */
    private static final double CLEAR = 60;
    private static final double FLAPS = 0.7;

    /** How far what its jets blow is to be turned ahead: all the way, as long as it rolls fast with its power off. */
    double pushes(final Controls next, final Readings now) {
        return of.slippery() && now.rolling() && next.power() <= IDLES && now.speed() > FAST * of.speeds().lands() ? 1
                : 0;
    }

    /** How far they are to be open, asked for {@code next}, {@code was} the last; it is to go at {@code speed}. */
    double open(final Controls next, final Controls was, final Readings now, final double speed) {
        if (!of.spoiled() || next.power() > IDLES) {
            return 0;
        }
        if (now.rolling()) {
            return now.speed() > (was.spoils() > 0 ? SLOW : FAST) * of.speeds().lands() ? 1 : 0;
        }
        return now.powered() && now.under().far() > CLEAR && next.flaps() < FLAPS ? MOST * Math.clamp((now.speed()
                - Math.max(speed, of.least(now)) - OVER) / MORE, 0, 1) * Math.clamp((NEAR - now.nears()) / LESS, 0, 1)
                : 0;
    }
}
