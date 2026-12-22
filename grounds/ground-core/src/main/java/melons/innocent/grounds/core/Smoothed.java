package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * A land's measured heights made smooth between their points, and nothing more: a curved patch over each square of
 * four points, as high as the data at each of its points and leaning there as the data's neighbours say, so that
 * height and slope run on unbroken from square to square. No detail is invented; it is only what the points' own
 * slopes imply.
 *
 * <p>The slope at a point is had each way from the two squares beside it: where they climb or fall alike, the
 * harmonic mean of their two climbs, which is never more than twice the lesser of them, so a curve between two points
 * never overshoots either (as a monotone cubic's); where one climbs and the other falls, as at a ridge, a valley's
 * floor or a sharp turn, nothing, so the point is the highest or lowest of the curve there. At the land's border
 * the slope is the one square's climb inward. How a slope turns one way as the other is crossed is had in the same
 * way from the slopes of the points beside. What is dug in the land is cut afterward, by whoever has the land, and is
 * not smoothed.
 *
 * <p>Between points it is a bicubic Hermite patch: so it passes exactly through every point, and its height and
 * slope are continuous everywhere. It is worked out once, when it is made; asking it is then a few reads and sums.
 */
public final class Smoothed implements Heights {

    private final Heights data;
    private final double apart;
    private final double wide;
    private final double deep;
    private final int columns;
    private final int rows;
    private final int halvings;
    private final float[] high;
    private final float[] east;
    private final float[] north;
    private final float[] twist;

    /**
     * The heights {@code data} has at points {@code apart} each way over a land so {@code wide} and {@code deep},
     * centred where across and along are nothing, made smooth; the land drawn and walked {@code halvings} times
     * finer than its points.
     */
    public Smoothed(final Heights data, final double apart, final double wide, final double deep,
                    final int halvings) {
        this.data = data;
        this.apart = apart;
        this.wide = wide;
        this.deep = deep;
        this.halvings = halvings;
        this.columns = (int) Math.round(wide / apart) + 1;
        this.rows = (int) Math.round(deep / apart) + 1;
        this.high = new float[columns * rows];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                high[row * columns + column] = (float) data.high(column * apart - wide / 2, row * apart - deep / 2);
            }
        }
        this.east = new float[high.length];
        this.north = new float[high.length];
        this.twist = new float[high.length];
        sloped(high, east, 1, columns);
        sloped(high, north, columns, rows);
        final float[] one = new float[high.length];
        final float[] other = new float[high.length];
        sloped(east, one, columns, rows);
        sloped(north, other, 1, columns);
        for (int point = 0; point < high.length; point++) {
            twist[point] = (one[point] + other[point]) / 2;
        }
    }

    /**
     * Fills {@code slopes} with how {@code values} climb a point to the next, along lines whose points are {@code by}
     * apart in the arrays and {@code count} long.
     */
    private void sloped(final float[] values, final float[] slopes, final int by, final int count) {
        final int lines = values.length / count;
        for (int line = 0; line < lines; line++) {
            final int first = by == 1 ? line * count : line;
            for (int k = 0; k < count; k++) {
                final int at = first + k * by;
                if (k == 0) {
                    slopes[at] = values[at + by] - values[at];
                } else if (k == count - 1) {
                    slopes[at] = values[at] - values[at - by];
                } else {
                    slopes[at] = (float) limited(values[at] - values[at - by], values[at + by] - values[at]);
                }
            }
        }
    }

    /** The slope at a point from the climbs of the squares behind and ahead of it, held so it never overshoots. */
    private double limited(final double behind, final double ahead) {
        return behind * ahead > 0 ? 2 * behind * ahead / (behind + ahead) : 0;
    }

    /** How far apart its points are. */
    public double apart() {
        return apart;
    }

    /** How many times finer than its points the land is drawn and walked, as halvings. */
    public int halvings() {
        return halvings;
    }

    @Override
    public double apart(final double usual) {
        return usual / (1 << halvings);
    }

    @Override
    public double high(final double across, final double along) {
        final Patch patch = new Patch(across, along);
        final double s = patch.s;
        final double t = patch.t;
        final double[] hs = {1 - s * s * (3 - 2 * s), s * s * (3 - 2 * s), s * (1 - s) * (1 - s), s * s * (s - 1)};
        final double[] ht = {1 - t * t * (3 - 2 * t), t * t * (3 - 2 * t), t * (1 - t) * (1 - t), t * t * (t - 1)};
        return patch.summed(hs, ht);
    }

    /**
     * How it climbs at a spot: centimetres up for each eastward across, and for each along, as the spot's
     * {@code across} and {@code along}; its {@code up} is nothing.
     */
    public Spot slope(final double across, final double along) {
        final Patch patch = new Patch(across, along);
        final double s = patch.s;
        final double t = patch.t;
        final double[] hs = {1 - s * s * (3 - 2 * s), s * s * (3 - 2 * s), s * (1 - s) * (1 - s), s * s * (s - 1)};
        final double[] ht = {1 - t * t * (3 - 2 * t), t * t * (3 - 2 * t), t * (1 - t) * (1 - t), t * t * (t - 1)};
        final double[] ds = {6 * s * (s - 1), 6 * s * (1 - s), (1 - s) * (1 - 3 * s), s * (3 * s - 2)};
        final double[] dt = {6 * t * (t - 1), 6 * t * (1 - t), (1 - t) * (1 - 3 * t), t * (3 * t - 2)};
        return new Spot(patch.edge(true) ? 0 : patch.summed(ds, ht) / apart, 0,
                patch.edge(false) ? 0 : patch.summed(hs, dt) / apart);
    }

    /** Which way it faces at a spot, upward and leaning down its slope. */
    @Override
    public Optional<Spot> faces(final double across, final double along) {
        final Spot climbs = slope(across, along);
        return Optional.of(new Spot(-climbs.across(), 1, -climbs.along()).unit());
    }

    @Override
    public Ground cover(final double over, final double upward) {
        return data.cover(over, upward);
    }

    /** The square of four points a spot is over, and how far across it the spot is each way, of one. */
    private final class Patch {

        private final int at;
        private final double s;
        private final double t;
        private final boolean beyondAcross;
        private final boolean beyondAlong;

        private Patch(final double across, final double along) {
            final double far = (across + wide / 2) / apart;
            final double back = (along + deep / 2) / apart;
            final double x = Math.clamp(far, 0, columns - 1);
            final double z = Math.clamp(back, 0, rows - 1);
            this.beyondAcross = far != x;
            this.beyondAlong = back != z;
            final int column = Math.min((int) x, columns - 2);
            final int row = Math.min((int) z, rows - 2);
            this.at = row * columns + column;
            this.s = x - column;
            this.t = z - row;
        }

        /** Whether the spot was beyond the land's border, across or along: there the land is as at its border. */
        private boolean edge(final boolean across) {
            return across ? beyondAcross : beyondAlong;
        }

        /** The patch's sum, by the weights of its four corners' heights, slopes and twists, each way. */
        private double summed(final double[] ws, final double[] wt) {
            final int[] corners = {at, at + 1, at + columns, at + columns + 1};
            double sum = 0;
            for (int corner = 0; corner < 4; corner++) {
                final int i = corner % 2;
                final int j = corner / 2;
                final int point = corners[corner];
                sum += ws[i] * wt[j] * high[point] + ws[2 + i] * wt[j] * east[point] + ws[i] * wt[2 + j] * north[point]
                        + ws[2 + i] * wt[2 + j] * twist[point];
            }
            return sum;
        }
    }
}
