package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Spot;

import java.util.Arrays;
import java.util.BitSet;
import java.util.List;

/**
 * The cells whose middles are inside an outline.
 *
 * @param outline it
 */
record Drawn(Outline outline) {

    private static final double CELLS = Patch.TO_A_DEGREE;

    /** They, with room for so many more all round. */
    Patch patch(final int room) {
        final List<Spot> corners = outline.rings().stream().flatMap(List::stream).toList();
        final double top = corners.stream().mapToDouble(this::down).min().orElseThrow();
        final double bottom = corners.stream().mapToDouble(this::down).max().orElseThrow();
        final double left = corners.stream().mapToDouble(this::across).min().orElseThrow();
        final double right = corners.stream().mapToDouble(this::across).max().orElseThrow();
        final int north = (int) Math.floor(top) - room;
        final int west = (int) Math.floor(left) - room;
        final int rows = (int) Math.ceil(bottom) + room - north;
        final int columns = (int) Math.ceil(right) + room - west;
        final BitSet cells = new BitSet(rows * columns);
        for (int row = 0; row < rows; row++) {
            final double[] shores = shores(north + row + 0.5);
            for (int one = 0; one + 1 < shores.length; one += 2) {
                final int from = (int) Math.ceil(shores[one] - west - 0.5);
                final int to = (int) Math.ceil(shores[one + 1] - west - 0.5);
                cells.set(row * columns + from, row * columns + to);
            }
        }
        return new Patch(north, west, rows, columns, cells);
    }

    /** Where along a line from west to east there is a shore, in order. */
    private double[] shores(final double down) {
        return outline.rings().stream().flatMapToDouble(ring -> {
            final double[] found = new double[ring.size()];
            int many = 0;
            for (int next = 1; next < ring.size(); next++) {
                final double from = down(ring.get(next - 1));
                final double to = down(ring.get(next));
                if (from > down != to > down) {
                    final double share = (down - from) / (to - from);
                    found[many++] = across(ring.get(next - 1)) * (1 - share) + across(ring.get(next)) * share;
                }
            }
            return Arrays.stream(found, 0, many);
        }).sorted().toArray();
    }

    private double down(final Spot spot) {
        return (90 - spot.north()) * CELLS;
    }

    private double across(final Spot spot) {
        return (spot.east() + 180) * CELLS;
    }
}
