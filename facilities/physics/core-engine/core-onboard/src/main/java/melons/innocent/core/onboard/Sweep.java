package melons.innocent.core.onboard;

/**
 * The land ahead as it is looked over, one spot of its way after another and then all of it again: how high an aircraft
 * has to be by now to come over each. In metres.
 *
 * @param next which spot is looked at next
 * @param most the highest it has to be for those looked at this time
 * @param last and for all of them the last time
 */
public record Sweep(int next, double most, double last) {

    /** How many spots there are. */
    static final int MANY = 60;

    /** Nothing looked at. */
    Sweep() {
        this(0, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY);
    }

    /** The next one looked at, for which it has to be so {@code high}. */
    Sweep looked(final double high) {
        final double now = Math.max(most, high);
        return next + 1 < MANY ? new Sweep(next + 1, now, last) : new Sweep(0, Double.NEGATIVE_INFINITY, now);
    }

    /** How high it has to be, for all that has been seen. */
    double high() {
        return Math.max(most, last);
    }
}
