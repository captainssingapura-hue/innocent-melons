package melons.innocent.earth.regions;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntToDoubleFunction;

/**
 * The ground near one leg of a drawn border, and the best ways over it from where the leg is come to.
 */
final class Stretch {

    /** How far off the leg it goes, in kilometres. */
    static final double OFF = 45;

    private final Ground ground;
    private final Leg leg;
    private final int top;
    private final int left;
    private final int high;
    private final int wide;
    private final double[] least;
    private final int[] before;

    /** That near {@code leg}. */
    Stretch(final Ground ground, final Leg leg) {
        this.ground = ground;
        this.leg = leg;
        final int from = ground.cell(leg.from());
        final int to = ground.cell(leg.to());
        final int columns = ground.columns();
        final int down = (int) Math.ceil(OFF / Ground.KM);
        final int across = (int) Math.ceil(down / Math.min(ground.narrow(from), ground.narrow(to)));
        this.top = Math.max(0, Math.min(from / columns, to / columns) - down);
        this.left = Math.max(0, Math.min(from % columns, to % columns) - across);
        this.high = Math.min(ground.rows(), Math.max(from / columns, to / columns) + down + 1) - top;
        this.wide = Math.min(columns, Math.max(from % columns, to % columns) + across + 1) - left;
        this.least = new double[high * wide];
        this.before = new int[high * wide];
        Arrays.fill(least, Double.MAX_VALUE);
        Arrays.fill(before, -1);
    }

    /** Where a cell is among this stretch's own, or -1 where it is not. */
    private int own(final int cell) {
        final int row = cell / ground.columns() - top;
        final int column = cell % ground.columns() - left;
        return row < 0 || column < 0 || row >= high || column >= wide || leg.off(ground.spot(cell)) > OFF ? -1
                : row * wide + column;
    }

    /** The greatest there is of something on it. */
    double greatest(final IntToDoubleFunction something) {
        double greatest = 0;
        for (int one = 0; one < least.length; one++) {
            final int cell = (one / wide + top) * ground.columns() + one % wide + left;
            if (own(cell) >= 0) {
                greatest = Math.max(greatest, something.applyAsDouble(cell));
            }
        }
        return greatest;
    }

    /** The best ways found from cells come to at such costs, a kilometre at each cell costing what is said. */
    void from(final Map<Integer, Double> begun, final IntToDoubleFunction cost) {
        final Lowest next = new Lowest();
        begun.forEach((cell, spent) -> {
            if (own(cell) >= 0) {
                least[own(cell)] = spent;
                next.add(spent, cell);
            }
        });
        while (!next.isEmpty()) {
            final double spent = next.number();
            final int cell = next.next();
            if (spent > least[own(cell)]) {
                continue;
            }
            for (int one = 0; one < 9; one++) {
                final int down = one / 3 - 1;
                final int across = one % 3 - 1;
                final int beside = ground.beside(cell, down, across);
                final int own = beside < 0 ? -1 : own(beside);
                if (own >= 0) {
                    final double sum = spent + cost.applyAsDouble(beside) * Math.hypot(down, across * ground.narrow(
                            beside));
                    if (sum < least[own]) {
                        least[own] = sum;
                        before[own] = cell;
                        next.add(sum, beside);
                    }
                }
            }
        }
    }

    /** What it cost to come to each cell no further than so many kilometres from the leg's end. */
    Map<Integer, Double> come(final double near) {
        final Map<Integer, Double> come = new HashMap<>();
        final int end = ground.cell(leg.to());
        final int down = (int) Math.ceil(near / Ground.KM);
        final int across = (int) Math.ceil(down / ground.narrow(end));
        for (int row = -down; row <= down; row++) {
            for (int column = -across; column <= across; column++) {
                final int cell = ground.beside(end, row, column);
                if (cell >= 0 && own(cell) >= 0 && least[own(cell)] < Double.MAX_VALUE && ground.spot(cell).km(leg.to())
                        <= near) {
                    come.put(cell, least[own(cell)]);
                }
            }
        }
        return come;
    }

    /** The cell before one on the best way to it, or -1 where the way begins there. */
    int before(final int cell) {
        final int own = own(cell);
        if (own < 0 || least[own] == Double.MAX_VALUE) {
            throw new IllegalStateException("no way was found to " + ground.spot(cell));
        }
        return before[own];
    }
}
