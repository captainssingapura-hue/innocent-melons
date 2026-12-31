package melons.innocent.core.onboard;

/**
 * An aeroplane set down with no engine left: it glides straight on, as fast as lets it go far and still leaves it
 * something to be let down with, is let down softly on whatever it comes to, and braked there.
 *
 * @param of what is known of it
 */
record Powerless(Figures of) {

    /** From how high it is let down, in seconds at the rate it sinks; its flaps go down with that. */
    private static final double FLARES = 3.2;
    /** How quickly it is steered back to its heading as it rolls, a second, and how hard it is braked. */
    private static final double STEERS = 0.5;
    private static final double BRAKES = 0.6;

    /** What it does to go on the way {@code heading} points, going as {@code now}, a step of {@code seconds}. */
    Hands.Does done(final double heading, final Readings now, final Trims trims, final double seconds) {
        final Held held = new Held(heading, now.high(), of.speeds().climbs());
        final Hands hands = new Hands(of);
        if (now.rolling()) {
            return hands.rolled(new Rolling(of.stands(), STEERS * held.off(now.track()), 0, 1, BRAKES), now, trims,
                    seconds);
        }
        final Autopilot autopilot = new Autopilot(of);
        final Softly softly = new Softly(now.speed());
        final double far = now.under().far();
        final double glides = autopilot.kept(0, held.speed(), now, 0);
        final boolean flares = far < Math.max(3, -now.climbs() * softly.from(FLARES));
        final Wanted goes = autopilot.wanted(held, now).rising(flares ? Math.max(glides, softly.climbs(far, now.under()
                .rises(), now.climbs())) : glides, flares ? 1 : 0);
        return hands.done(flares ? softly.pointed(goes, far, now.track()) : goes, now, trims, seconds);
    }
}
