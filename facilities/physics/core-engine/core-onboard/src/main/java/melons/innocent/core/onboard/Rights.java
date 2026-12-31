package melons.innocent.core.onboard;

/**
 * An aeroplane given to its system lying on its side or upside down, or pointing far up or down: it is rolled the short
 * way round till its wings are level, and its nose brought to where the sky ends only then.
 *
 * @param of what is known of it
 */
record Rights(Figures of) {

    /** Leaning no further than this, and its nose no further up, or down, it is flown on as it is, in radians. */
    private static final double LEANS = Math.toRadians(65);
    private static final double RISES = Math.toRadians(32);
    private static final double DIVES = Math.toRadians(-18);
    /** How much of all the stick each is asked for, for each radian it is off. */
    private static final double ROLLS = 0.7;
    private static final double PITCHES = 1.6;

    /** Whether it has to be righted, going as {@code now}. */
    boolean asked(final Readings now) {
        return Math.abs(now.bank()) > LEANS || now.pitch() > RISES || now.pitch() < DIVES;
    }

    /** What is done for that, its power so far on, a step of {@code seconds}: off as it dives, on as it climbs. */
    Hands.Does done(final Readings now, final Trims trims, final double power, final double seconds) {
        final double lever = Math.clamp(power + Math.signum(now.pitch()) * seconds, 0, 1);
        final double noses = Math.abs(now.bank()) > LEANS ? 0 : -PITCHES * now.pitch();
        return new Tumbles(of).done(new Moved(Math.clamp(noses, -1, 1), Math.clamp(-ROLLS * now.bank(), -1, 1), 0, 0),
                now, trims, lever, seconds);
    }
}
