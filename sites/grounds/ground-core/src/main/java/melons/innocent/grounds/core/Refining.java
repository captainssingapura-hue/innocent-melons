package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.Points;

import java.util.function.IntConsumer;
import java.util.stream.IntStream;

/**
 * What was measured of a land more finely, made into a grid that can be put in it ({@link Refined}). The finer heights
 * count for all well within what was measured so, and for less and less toward its border, so there is no step where
 * the one goes over into the other. Where a finer height is nowhere near what the land has there it is a fault of the
 * measuring, and is mended from what is round it.
 */
public final class Refining {

    /** What was measured more finely. */
    public interface Finer {

        /** How high it is there, in centimetres as the land has them; no number, where it was not measured. */
        double high(double across, double along);

        /** How far within what was measured a spot is, in centimetres; less than nothing, outside. */
        double within(double across, double along);
    }

    /** Further from what the land has than this, a height is a fault; so are those so many points about it. */
    private static final double FAULT = 30_000;
    private static final int ABOUT = 3;
    /** How often what is mended is evened. */
    private static final int EVENED = 300;
    /** How far within its border the finer heights have come to count for all. */
    private static final double WHOLLY = 30_000;

    private final Heights land;
    private final Points points;
    private final int columns;
    private final int rows;
    private final float[] high;
    private final int mended;

    /** {@code finer} for {@code land}, in the oblong {@code round} it, at points {@code apart} each way. */
    public Refining(final Heights land, final Finer finer, final Bounds round, final double apart) {
        this.land = land;
        final double west = Math.floor(round.least().across() / apart) * apart;
        final double south = Math.floor(round.least().along() / apart) * apart;
        this.columns = (int) Math.ceil((round.most().across() - west) / apart) + 1;
        this.rows = (int) Math.ceil((round.most().along() - south) / apart) + 1;
        this.points = new Points(west, south, apart, columns, rows);
        this.high = new float[columns * rows];
        each(at -> {
            final double was = land.high(across(at), along(at));
            final double now = finer.within(across(at), along(at)) > 0 ? finer.high(across(at), along(at)) : was;
            // a fault is left as no number, and so is not lost sight of
            high[at] = Math.abs(now - was) < FAULT ? (float) now : Float.NaN;
        });
        this.mended = mended();
        each(at -> {
            final double share = Math.clamp(finer.within(across(at), along(at)) / WHOLLY, 0, 1);
            final double was = land.high(across(at), along(at));
            high[at] = (float) (was + (high[at] - was) * share * share * (3 - 2 * share));
        });
    }

    /** The grid, the land's heights being counted from {@code over} metres over the sea. */
    public HeightGrid grid(final double over) {
        return new HeightGrid(points, over, new Figures(high));
    }

    private void each(final IntConsumer what) {
        IntStream.range(0, rows).parallel().forEach(row -> IntStream.range(row * columns, (row + 1) * columns).forEach(
                what));
    }

    private double across(final int at) {
        return points.west() + at % columns * points.apart();
    }

    private double along(final int at) {
        return points.south() + at / columns * points.apart();
    }

    /** Fills every fault and what is about it with what the ground round it comes to; and says how many points. */
    private int mended() {
        final int[] faults = IntStream.range(0, high.length).filter(at -> Float.isNaN(high[at])).toArray();
        final boolean[] fault = new boolean[high.length];
        for (final int at : faults) {
            for (int row = Math.max(0, at / columns - ABOUT); row <= Math.min(rows - 1, at / columns + ABOUT); row++) {
                for (int column = Math.max(0, at % columns - ABOUT); column <= Math.min(columns - 1, at % columns
                        + ABOUT); column++) {
                    fault[row * columns + column] = true;
                }
            }
        }
        final int[] mend = faults.length == 0 ? faults : IntStream.range(0, high.length).filter(at -> fault[at])
                .toArray();
        for (final int at : mend) {
            high[at] = (float) land.high(across(at), along(at));
        }
        for (int time = 0; time < EVENED; time++) {
            for (final int at : mend) {
                final int column = at % columns;
                final int row = at / columns;
                if (column > 0 && row > 0 && column < columns - 1 && row < rows - 1) {
                    high[at] = (high[at - 1] + high[at + 1] + high[at - columns] + high[at + columns]) / 4;
                }
            }
        }
        return mend.length;
    }

    /** How many of its points were at or about a fault, and are mended. */
    public int mendedPoints() {
        return mended;
    }
}
