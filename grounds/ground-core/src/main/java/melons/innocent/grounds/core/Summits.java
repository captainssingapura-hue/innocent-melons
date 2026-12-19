package melons.innocent.grounds.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The summits of a land, found from its own height as nature left it and nothing else: each spot that is the highest
 * for {@code round} centimetres every way and stands {@code clear} centimetres over the land that far off, taken round
 * it. Looked for on points {@code step} apart and then put on the highest of the land's own points beside it. The
 * highest first.
 */
public record Summits(Relief relief, double step, double round, double clear) {

    /** A summit: where it is, across and along, and how high. */
    public record Summit(double across, double along, double high) {
    }

    private static final int RING = 8;

    /** The summits a kilometre apart at the least that stand 80 m over what is a kilometre off. */
    public Summits(final Relief relief) {
        this(relief, 4 * relief.apart(), 100_000, 8_000);
    }

    public List<Summit> all() {
        final int columns = (int) Math.floor(relief.side() / step) + 1;
        final int rows = (int) Math.floor(relief.deep() / step) + 1;
        final double[] high = new double[columns * rows];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                high[row * columns + column] = relief.natural(across(column), along(row));
            }
        }
        final int reach = (int) Math.ceil(round / step);
        final List<Summit> found = new ArrayList<>();
        for (int row = 1; row < rows - 1; row++) {
            for (int column = 1; column < columns - 1; column++) {
                if (highest(high, columns, rows, column, row, reach) && stands(column, row)) {
                    found.add(topped(across(column), along(row)));
                }
            }
        }
        found.sort(Comparator.comparingDouble(Summit::high).reversed());
        return found;
    }

    private double across(final int column) {
        return column * step - relief.side() / 2;
    }

    private double along(final int row) {
        return row * step - relief.deep() / 2;
    }

    /** Whether the point is higher than every other within reach: of two as high, the earlier is taken. */
    private boolean highest(final double[] high, final int columns, final int rows, final int column, final int row,
                            final int reach) {
        final int at = row * columns + column;
        for (int z = Math.max(0, row - reach); z <= Math.min(rows - 1, row + reach); z++) {
            for (int x = Math.max(0, column - reach); x <= Math.min(columns - 1, column + reach); x++) {
                final int other = z * columns + x;
                if (other != at && (high[other] > high[at] || high[other] == high[at] && other < at)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Whether the point stands clear of the land round it, taken at eight places as far off as the summits are. */
    private boolean stands(final int column, final int row) {
        double about = 0;
        for (int way = 0; way < RING; way++) {
            final double turned = 2 * Math.PI * way / RING;
            about += relief.natural(within(across(column) + round * Math.cos(turned), relief.side()), within(
                    along(row) + round * Math.sin(turned), relief.deep()));
        }
        return relief.natural(across(column), along(row)) - about / RING >= clear;
    }

    private double within(final double at, final double whole) {
        return Math.clamp(at, -whole / 2, whole / 2);
    }

    /** The highest of the land's own points within a step of a spot. */
    private Summit topped(final double across, final double along) {
        Summit best = new Summit(across, along, relief.natural(across, along));
        final int about = (int) Math.round(step / relief.apart());
        for (int z = -about; z <= about; z++) {
            for (int x = -about; x <= about; x++) {
                final double there = within(across + x * relief.apart(), relief.side());
                final double then = within(along + z * relief.apart(), relief.deep());
                final double high = relief.natural(there, then);
                best = high > best.high() ? new Summit(there, then, high) : best;
            }
        }
        return best;
    }
}
