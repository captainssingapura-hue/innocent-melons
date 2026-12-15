package melons.innocent.testkit.playground;

/**
 * What a figure of some size should manage, by its own measures: how a riser, a gap or a slope should come out for
 * it. They are the plan for surface moves' own figures, which are to be set by eye; what that plan leaves open is
 * open here.
 *
 * @param size how big the figure is, of its full size
 */
public record Measures(double size) {

    /** At full size, in centimetres: a step up or down, the highest it climbs, and a stride. */
    private static final double STEP = 0.16 * 188;
    private static final double CLIMB = 1.1 * 188;
    private static final double STRIDE = 75;
    /** How wide a foot is, how far out from the middle one reaches, and how wide the body is. */
    private static final double FOOT = 12;
    private static final double REACH = 30;
    private static final double WIDE = 64;
    /** The steepest slope it walks, in degrees. */
    private static final double STEEPEST = 45;

    /** The surface going up by {@code high} at once, or down where that is under nothing. */
    public Outcome riser(final double high) {
        if (Math.abs(high) <= STEP * size) {
            return Outcome.WALKED;
        }
        if (high < 0) {
            return Outcome.FELL;
        }
        return high <= CLIMB * size ? Outcome.CLIMBED : Outcome.STOPPED;
    }

    /** No surface for {@code wide}, the far side higher by {@code high}: half a stride is crossed, over one is not. */
    public Outcome gap(final double wide, final double high) {
        if (wide > STRIDE * size) {
            return Outcome.FELL;
        }
        return wide > STRIDE * size / 2 ? Outcome.OPEN : riser(high);
    }

    /** A slope up or down of {@code degrees}. */
    public Outcome slope(final double degrees) {
        if (Math.abs(degrees) <= STEEPEST) {
            return Outcome.WALKED;
        }
        return degrees > 0 ? Outcome.STOPPED : Outcome.OPEN;
    }

    /** A plank {@code wide}: walked where both feet go on it side by side, and not gone onto where it takes balance. */
    public Outcome plank(final double wide) {
        return wide >= 2 * FOOT * size ? Outcome.WALKED : Outcome.STOPPED;
    }

    /**
     * Two planks side by side, each {@code wide} and the one so far from the other, the right one higher by
     * {@code high}: walked with a foot on each, where both are in reach of a foot and within a step of each other.
     */
    public Outcome twin(final double wide, final double apart, final double high) {
        if (wide >= FOOT * size && apart / 2 + FOOT * size <= REACH * size && high <= STEP * size) {
            return Outcome.WALKED;
        }
        return apart > WIDE * size ? Outcome.FELL : Outcome.STOPPED;
    }

    /** One thing and then another: open where either is, else what comes of the second unless it is simply walked. */
    public Outcome both(final Outcome first, final Outcome then) {
        if (first == Outcome.OPEN || then == Outcome.OPEN) {
            return Outcome.OPEN;
        }
        return then == Outcome.WALKED ? first : then;
    }
}
