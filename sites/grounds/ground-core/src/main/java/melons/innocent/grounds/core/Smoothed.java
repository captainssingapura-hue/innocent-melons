package melons.innocent.grounds.core;

import java.util.function.DoubleBinaryOperator;
import java.util.List;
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
 * never overshoots either (as a monotone cubic's). Where one climbs and the other falls, as at a ridge's crest or a
 * valley's floor, there is no one slope: **each side has its own**, the climb of its own square, so two steep flanks
 * meet in an edge at the point, as rock does, and the point is still the highest or lowest there. That holds where
 * the gentler flank is steep; where it is gentle the slope is nothing on both sides and the top is round, as a
 * grassed hill's is; between the two it goes from the one to the other. And a steep crest is first raised to where
 * its flanks meet, heights measured from afar being rounded there: so it is higher than the data at such a point,
 * and nowhere lower. At the land's border
 * the slope is the one square's climb inward. How a slope turns one way as the other is crossed is had in the same
 * way from the slopes of the points beside. What is dug in the land is cut afterward, by whoever has the land, and is
 * not smoothed.
 *
 * <p>Between points it is a bicubic Hermite patch: so it passes exactly through every point, and its height and
 * slope are continuous everywhere. It is worked out once, when it is made; asking it is then a few reads and sums.
 */
public final class Smoothed implements Heights {

    private final Heights data;
    /** Flanks gentler than this, a climb for a way along, meet in a round top; steeper than the other, in an edge. */
    private static final double GENTLE = 0.25;
    private static final double STEEP = 0.6;

    private final double apart;
    private final double wide;
    private final double deep;
    private final int columns;
    private final int rows;
    private final int halvings;
    private final float[] high;
    /** A point's slope eastward as the square before it has it, and as the square beyond it; and northward. */
    private final float[] east;
    private final float[] eastOn;
    private final float[] north;
    private final float[] northOn;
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
        this.eastOn = new float[high.length];
        this.north = new float[high.length];
        this.northOn = new float[high.length];
        this.twist = new float[high.length];
        // -Dland.crests=round has every top round, as the land was first made smooth, to compare by
        final boolean edged = !"round".equals(System.getProperty("land.crests"));
        if (edged) {
            crested();
        }
        sloped(high, east, eastOn, 1, columns, edged);
        sloped(high, north, northOn, columns, rows, edged);
        final float[] one = new float[high.length];
        final float[] other = new float[high.length];
        final float[] easts = new float[high.length];
        final float[] norths = new float[high.length];
        for (int point = 0; point < high.length; point++) {
            easts[point] = (east[point] + eastOn[point]) / 2;
            norths[point] = (north[point] + northOn[point]) / 2;
        }
        sloped(easts, one, one, columns, rows, false);
        sloped(norths, other, other, 1, columns, false);
        for (int point = 0; point < high.length; point++) {
            twist[point] = (one[point] + other[point]) / 2;
        }
    }

    /**
     * Fills {@code before} and {@code beyond} with how {@code values} climb a point to the next, as the square before
     * a point has it and as the square beyond it, along lines whose points are {@code by} apart in the arrays and
     * {@code count} long. The two are one slope but where the values turn at a point and {@code edged}: there each
     * is its own square's climb, as much of it as the gentler of the two is steep.
     */
    private void sloped(final float[] values, final float[] before, final float[] beyond, final int by,
                        final int count, final boolean edged) {
        final int lines = values.length / count;
        for (int line = 0; line < lines; line++) {
            final int first = by == 1 ? line * count : line;
            for (int k = 0; k < count; k++) {
                final int at = first + k * by;
                final double behind = k == 0 ? values[at + by] - values[at] : values[at] - values[at - by];
                final double ahead = k == count - 1 ? behind : values[at + by] - values[at];
                final double sharp = edged && behind * ahead < 0 ? sharp(Math.min(Math.abs(behind), Math.abs(ahead)))
                        : 0;
                final double smooth = limited(behind, ahead);
                before[at] = (float) (sharp > 0 ? sharp * behind : smooth);
                beyond[at] = (float) (sharp > 0 ? sharp * ahead : smooth);
            }
        }
    }

    /** The slope at a point from the climbs of the squares behind and ahead of it, held so it never overshoots. */
    private double limited(final double behind, final double ahead) {
        return behind * ahead > 0 ? 2 * behind * ahead / (behind + ahead) : 0;
    }

    /**
     * Raises each crest to where its two flanks meet. Heights measured from afar are rounded at a sharp top: the
     * point at a crest is lower than the edge the slopes either side of it are making for, and the points beside it
     * climb less than the flanks beyond them. So at a point no lower than its neighbours each way, the flank on each
     * side is taken as the steeper of the two squares beyond the point's own, carried on from the point's neighbour,
     * and the point is raised to where the two meet, as much of the way as the gentler flank is steep; by the more of
     * what the two ways say. Nothing is lowered, and no point that is not a crest is moved.
     */
    private void crested() {
        final float[] was = high.clone();
        for (int row = 3; row < rows - 3; row++) {
            for (int column = 3; column < columns - 3; column++) {
                final int at = row * columns + column;
                high[at] = (float) (was[at] + Math.max(rise(was, at, 1), rise(was, at, columns)));
            }
        }
    }

    /** How far the crest at {@code at} is under where its flanks meet, along points {@code by} apart in the array. */
    private double rise(final float[] was, final int at, final int by) {
        if (was[at] < was[at - by] || was[at] < was[at + by]) {
            return 0;
        }
        final double left = Math.max(was[at - by] - was[at - 2 * by], was[at - 2 * by] - was[at - 3 * by]);
        final double right = Math.max(was[at + by] - was[at + 2 * by], was[at + 2 * by] - was[at + 3 * by]);
        if (left <= 0 || right <= 0) {
            return 0;
        }
        final double where = Math.clamp((was[at + by] - was[at - by] + right - left) / (left + right), -1, 1);
        final double meet = was[at - by] + left * (where + 1);
        // no more than half of what the gentler flank climbs in a square: the edge is within half a square of the point
        return Math.clamp(meet - was[at], 0, Math.min(left, right) / 2) * sharp(Math.min(left, right));
    }

    /**
     * How much of an edge two flanks meet in, the gentler of them climbing {@code climb} to the next point: nothing
     * where it climbs less than {@link #GENTLE} of the way, all of one where it climbs {@link #STEEP} of it.
     */
    private double sharp(final double climb) {
        return Math.clamp((climb / apart - GENTLE) / (STEEP - GENTLE), 0, 1);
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

    @Override
    public Ground cover(final double across, final double along, final double over, final double upward) {
        return data.cover(across, along, over, upward);
    }

    @Override
    public List<Still.Lying> waters(final DoubleBinaryOperator high) {
        return data.waters(high);
    }

    @Override
    public List<Housed> houses(final DoubleBinaryOperator high) {
        return data.houses(high);
    }

    @Override
    public List<Housed> houses(final double across, final double along, final double reach,
                               final DoubleBinaryOperator high) {
        return data.houses(across, along, reach, high);
    }

    @Override
    public List<Grown> grown(final DoubleBinaryOperator high) {
        return data.grown(high);
    }

    @Override
    public Optional<Woods> woods() {
        return data.woods();
    }

    @Override
    public boolean grows() {
        return data.grows();
    }

    @Override
    public List<Grown> grown(final double across, final double along, final double reach,
                             final DoubleBinaryOperator high) {
        return data.grown(across, along, reach, high);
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
                // a corner on the square's far side is behind its point, one on its near side beyond it
                sum += ws[i] * wt[j] * high[point] + ws[2 + i] * wt[j] * (i == 0 ? eastOn : east)[point]
                        + ws[i] * wt[2 + j] * (j == 0 ? northOn : north)[point] + ws[2 + i] * wt[2 + j] * twist[point];
            }
            return sum;
        }
    }
}
