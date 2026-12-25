package melons.innocent.sound.voices;

/**
 * What an engine says of itself at a step, for its voice: how fast it turns, how far its throttle is open, and how hard
 * it works. In turns a minute and shares of one.
 *
 * @param revs     how fast it turns, in turns a minute; nought stopped
 * @param throttle how far the throttle is open, as the cylinders get it: nought shut, one wide open
 * @param load     how hard it works: the torque it makes over the most it could at those revs, nought revving free
 * @param braking  how many of its cylinders its own brake is on in, a share of one: nought where it has none, or it is
 *                 off; heard only with the throttle shut
 */
public record EngineFacts(double revs, double throttle, double load, double braking) {

    public EngineFacts {
        if (!(revs >= 0 && revs < 50_000 && throttle >= 0 && throttle <= 1 && load >= 0 && load <= 1
                && braking >= 0 && braking <= 1)) {
            throw new IllegalArgumentException("an engine turning, its throttle and its load within reach: " + revs
                    + ", " + throttle + ", " + load + ", " + braking);
        }
    }

    /** No brake of its own on. */
    public EngineFacts(final double revs, final double throttle, final double load) {
        this(revs, throttle, load, 0);
    }

    /** At {@code revs}, the throttle shut, working nothing. */
    public EngineFacts(final double revs) {
        this(revs, 0, 0);
    }
}
