package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.Optional;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

/**
 * A land's heights with a part of it measured more finely: an oblong of points much nearer each other than the land's
 * own, and the land as it was everywhere else. The finer heights count for all well within what was measured so, and
 * for less and less toward its border, so there is no step where the one goes over into the other. Where a finer height
 * is nowhere near what the land has there it is a fault of the measuring, and is mended from what is round it.
 */
public final class Refined implements Overlaid {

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
    private final double west;
    private final double south;
    private final double apart;
    private final int columns;
    private final int rows;
    private final float[] high;
    private final int mended;

    /** {@code land} with {@code finer} in the oblong {@code round} it, at points {@code apart} each way. */
    public Refined(final Heights land, final Finer finer, final Bounds round,
                   final double apart) {
        this.land = land;
        this.apart = apart;
        this.west = Math.floor(round.least().across() / apart) * apart;
        this.south = Math.floor(round.least().along() / apart) * apart;
        this.columns = (int) Math.ceil((round.most().across() - west) / apart) + 1;
        this.rows = (int) Math.ceil((round.most().along() - south) / apart) + 1;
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

    private void each(final IntConsumer what) {
        IntStream.range(0, rows).parallel().forEach(row -> IntStream.range(row * columns, (row + 1) * columns).forEach(
                what));
    }

    private double across(final int at) {
        return west + at % columns * apart;
    }

    private double along(final int at) {
        return south + at / columns * apart;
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

    private boolean holds(final double across, final double along) {
        return across >= west && along >= south && across < west + (columns - 1) * apart && along < south + (rows - 1)
                * apart;
    }

    @Override
    public Heights land() {
        return land;
    }

    @Override
    public double high(final double across, final double along) {
        if (!holds(across, along)) {
            return land.high(across, along);
        }
        final double x = (across - west) / apart;
        final double z = (along - south) / apart;
        final int at = (int) z * columns + (int) x;
        final double s = x - (int) x;
        final double t = z - (int) z;
        return (1 - t) * ((1 - s) * high[at] + s * high[at + 1]) + t * ((1 - s) * high[at + columns] + s
                * high[at + columns + 1]);
    }

    /** Which way it faces, by how high it is two points to every side: a wall is a wall, and no point a facet. */
    @Override
    public Optional<Spot> faces(final double across, final double along) {
        final double aside = 2 * apart;
        if (!holds(across - aside, along - aside) || !holds(across + aside, along + aside)) {
            return land.faces(across, along);
        }
        return Optional.of(new Spot(high(across - aside, along) - high(across + aside, along), 2 * aside, high(across,
                along - aside) - high(across, along + aside)).unit());
    }
}
