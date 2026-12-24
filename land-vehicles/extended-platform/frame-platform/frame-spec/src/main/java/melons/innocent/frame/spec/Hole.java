package melons.innocent.frame.spec;

/**
 * A hole punched in a rail's side: round where it is as long as it is high, a slot with round ends where it is longer.
 * In centimetres.
 *
 * @param along where its middle is along the frame, ahead of the front axle; behind it less than nought
 * @param up    where its middle is over the rail's own middle height
 * @param length how long it is, end to end
 * @param high  how high it is
 */
public record Hole(double along, double up, double length, double high) {

    public Hole {
        if (high <= 0 || length < high) {
            throw new IllegalArgumentException("a hole at least as long as it is high: " + length + " by " + high);
        }
    }

    /** A round one, {@code across} across. */
    public Hole(final double along, final double up, final double across) {
        this(along, up, across, across);
    }
}
