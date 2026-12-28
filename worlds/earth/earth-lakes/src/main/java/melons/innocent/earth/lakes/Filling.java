package melons.innocent.earth.lakes;

import java.util.BitSet;
import java.util.function.IntToDoubleFunction;
import java.util.stream.IntStream;

/**
 * Water let grow, cell by cell, until it is as large as it is known to be.
 *
 * @param km how large that is, in square kilometres
 */
record Filling(double km) {

    /** Some water and as many of the cells of a piece as it takes, those first that {@code last} is least of. */
    Patch of(final BitSet water, final Patch among, final IntToDoubleFunction last) {
        final BitSet all = (BitSet) water.clone();
        double more = km - among.with(water).km();
        final int[] cells = among.cells().stream().filter(cell -> !water.get(cell)).boxed().sorted((one, other) ->
                Double.compare(last.applyAsDouble(one), last.applyAsDouble(other))).mapToInt(Integer::intValue)
                .toArray();
        final double[] sizes = IntStream.range(0, among.rows()).mapToDouble(among::cell).toArray();
        for (int next = 0; next < cells.length && more > 0; next++) {
            all.set(cells[next]);
            more -= sizes[cells[next] / among.columns()];
        }
        return among.with(all);
    }
}
