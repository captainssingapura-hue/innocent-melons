package melons.innocent.testkit;

/**
 * An oblong of level ground, in centimetres.
 *
 * @param left  the least of it across
 * @param right the most of it across
 * @param back  the least of it along
 * @param front the most of it along
 */
public record Plot(double left, double right, double back, double front) {

    /** It and so much more on every side; or so much less, where that is less than nothing. */
    Plot out(final double by) {
        return new Plot(left - by, right + by, back - by, front + by);
    }

    /** It moved. */
    Plot moved(final double across, final double along) {
        return new Plot(left + across, right + across, back + along, front + along);
    }

    /** How far the furthest corner of it is from the middle of all. */
    double reach() {
        return Math.hypot(Math.max(Math.abs(left), Math.abs(right)), Math.max(Math.abs(back), Math.abs(front)));
    }

    /** Whether any of it is any of {@code other}. */
    boolean meets(final Plot other) {
        return left < other.right && other.left < right && back < other.front && other.back < front;
    }
}
