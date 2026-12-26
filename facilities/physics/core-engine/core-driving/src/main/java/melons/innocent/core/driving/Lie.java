package melons.innocent.core.driving;

/**
 * How a road lies at a place along the line a rider keeps to: where that line is, how high, which way it heads, how
 * it bends, climbs and falls across, and how far its pavement reaches from the line to either side. In metres and
 * radians, in the world's frame, height counted up: across the world as x, along it as z. The line is the road's
 * own, the middle of the lane gone by, so it goes on unbroken where a road for one way joins a road for both.
 *
 * @param x       how far across the world the line is
 * @param z       and how far along
 * @param up      how high the road is on it
 * @param heading which way it heads, round from along the world toward across it, as a compass goes
 * @param bend    how sharply it bends, one over the radius, to the right as it is more
 * @param climb   how much it rises for a metre along
 * @param tilt    how much it falls for a metre to the right
 * @param left    how far the pavement reaches to the left of the line
 * @param right   and to the right
 */
public record Lie(double x, double z, double up, double heading, double bend, double climb, double tilt, double left,
                  double right) {

    public Lie {
        if (!Double.isFinite(x) || !Double.isFinite(z) || !Double.isFinite(up) || !Double.isFinite(heading)
                || !Double.isFinite(bend) || !Double.isFinite(climb) || !Double.isFinite(tilt) || !(left + right > 0)) {
            throw new IllegalArgumentException("a road lies somewhere, some way wide: " + x + ", " + z + ", " + up
                    + ", " + left + ", " + right);
        }
    }

    /** How far across the world the place {@code aside} to the right of the line is. */
    public double x(final double aside) {
        return x + aside * Math.cos(heading);
    }

    /** And how far along. */
    public double z(final double aside) {
        return z - aside * Math.sin(heading);
    }

    /** How high it is {@code aside} to the right of the line. */
    public double up(final double aside) {
        return up - aside * tilt;
    }

    /** How far to the right of the line something reaching {@code reach} either side may be at most. */
    public double rightmost(final double reach) {
        return Math.max(-left, right - reach);
    }

    /** And how far to the left, as a place to the right of the line: below nought. */
    public double leftmost(final double reach) {
        return Math.min(right, reach - left);
    }
}
