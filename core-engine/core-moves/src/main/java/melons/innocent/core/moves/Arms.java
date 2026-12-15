package melons.innocent.core.moves;

/**
 * The folding arms of a robot dog: how far out they are, and whether they are to be.
 *
 * @param far    how far out, from nothing, folded along its flanks, to one, spread
 * @param spread whether they are going out, or are out, and not in
 */
public record Arms(double far, boolean spread) {

    /** How long they take from folded to spread, in seconds. */
    private static final double TAKES = 0.6;

    /** Folded. */
    public Arms() {
        this(0, false);
    }

    /** A tick later. */
    public Arms stepped(final double seconds) {
        return new Arms(Math.clamp(far + (spread ? seconds : -seconds) / TAKES, 0, 1), spread);
    }

    /** To go out from now on, or in. */
    public Arms to(final boolean out) {
        return new Arms(far, out);
    }

    /** Whether they are wholly out. */
    public boolean out() {
        return far >= 1;
    }
}
