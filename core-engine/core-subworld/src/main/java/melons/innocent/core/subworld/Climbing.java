package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

import java.util.Locale;

/**
 * A climb under way: a maneuver that takes a walker from where it stands up onto something higher than it steps
 * onto, over some while. For now it is a description and a delay and no more: it says what is being done, takes as
 * long as it is said to, and has the walker's feet go straight up beside the thing for most of that while and then
 * in onto it. How the body holds itself in a climb is to come.
 *
 * @param from    where its feet were when it began
 * @param to      where its feet will be when it is done
 * @param onto    what it is climbing onto
 * @param seconds how long the whole of it takes
 * @param done    how long it has been at it
 */
public record Climbing(Spot from, Spot to, String onto, double seconds, double done) {

    /** How much of the while goes to rising, the rest to coming in over the top. */
    private static final double RISING = 0.7;

    /** The climb {@code seconds} further on. */
    public Climbing stepped(final double further) {
        return new Climbing(from, to, onto, seconds, Math.min(seconds, done + further));
    }

    /** Whether it is done. */
    public boolean over() {
        return done >= seconds;
    }

    /** Where its feet are now: straight up from where it began, then in onto what it climbs. */
    public Spot feet() {
        final double share = seconds == 0 ? 1 : done / seconds;
        final double up = Math.min(1, share / RISING);
        final double in = Math.max(0, (share - RISING) / (1 - RISING));
        return new Spot(from.across() + (to.across() - from.across()) * in, from.up() + (to.up() - from.up()) * up,
                from.along() + (to.along() - from.along()) * in);
    }

    /** What is being done, in words. */
    public String said() {
        return String.format(Locale.ENGLISH, "climbing onto %s, %.2f m up: %.1f s of %.1f", onto,
                (to.up() - from.up()) / 100, done, seconds);
    }
}
