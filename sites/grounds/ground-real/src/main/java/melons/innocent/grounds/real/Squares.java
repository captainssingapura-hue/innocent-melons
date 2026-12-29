package melons.innocent.grounds.real;

import java.util.Arrays;

/** A place in squares of 10 m, each with a figure written on it: nothing, or the last of what was laid over it. */
final class Squares {

    private static final double APART = 10;
    /** How much further than a road's own edge it is still in the pictures of it: a verge, a kerb, a ditch. */
    private static final double BESIDE = 3;

    private final Place place;
    private final int columns;
    private final int rows;
    private final byte[] squares;

    Squares(final Place place) {
        this.place = place;
        this.columns = (int) Math.ceil(place.wide() / APART);
        this.rows = (int) Math.ceil(place.deep() / APART);
        this.squares = new byte[columns * rows];
    }

    /** What is written at a spot; nothing, where that is beyond the place. */
    int at(final double north, final double east) {
        final int column = (int) Math.floor(column(east));
        final int row = (int) Math.floor(row(north));
        final boolean beyond = column < 0 || row < 0 || column >= columns || row >= rows;
        return beyond ? 0 : squares[row * columns + column];
    }

    /** {@code written} on every square a way covers. */
    void lay(final MappedWays.Way way, final int written) {
        if (way.outlined()) {
            filled(way, (byte) written);
        } else {
            lined(way, (byte) written);
        }
    }

    private double column(final double east) {
        return ((east - place.east()) * place.eastward() + place.wide() / 2) / APART;
    }

    private double row(final double north) {
        return ((north - place.north()) * place.northward() + place.deep() / 2) / APART;
    }

    private void mark(final int from, final int to, final int row, final byte written) {
        if (row >= 0 && row < rows && to >= 0 && from < columns) {
            Arrays.fill(squares, row * columns + Math.max(0, from), row * columns + Math.min(columns - 1, to) + 1,
                    written);
        }
    }

    /** Every square whose middle a way's line passes near enough. */
    private void lined(final MappedWays.Way way, final byte written) {
        final double near = (way.half() + BESIDE) / APART;
        for (int at = 1; at < way.points().size(); at++) {
            final double x = column(way.points().get(at - 1).east());
            final double z = row(way.points().get(at - 1).north());
            final double dx = column(way.points().get(at).east()) - x;
            final double dz = row(way.points().get(at).north()) - z;
            for (int row = (int) Math.floor(Math.min(z, z + dz) - near); row <= Math.max(z, z + dz) + near; row++) {
                for (int column = (int) Math.floor(Math.min(x, x + dx) - near); column <= Math.max(x, x + dx)
                        + near; column++) {
                    final double along = Math.clamp(((column + 0.5 - x) * dx + (row + 0.5 - z) * dz) / Math.max(1e-9, dx
                            * dx + dz * dz), 0, 1);
                    if (Math.hypot(column + 0.5 - x - along * dx, row + 0.5 - z - along * dz) <= near) {
                        mark(column, column, row, written);
                    }
                }
            }
        }
    }

    /** Every square whose middle is within a way's outline. */
    private void filled(final MappedWays.Way way, final byte written) {
        final double[] across = way.points().stream().mapToDouble(at -> column(at.east())).toArray();
        final double[] along = way.points().stream().mapToDouble(at -> row(at.north())).toArray();
        final int least = (int) Math.max(0, Math.floor(Arrays.stream(along).min().orElse(0)));
        final int most = (int) Math.min(rows - 1, Math.ceil(Arrays.stream(along).max().orElse(-1)));
        for (int row = least; row <= most; row++) {
            final double[] met = met(across, along, row + 0.5);
            for (int pair = 0; pair + 1 < met.length; pair += 2) {
                mark((int) Math.ceil(met[pair] - 0.5), (int) Math.floor(met[pair + 1] - 0.5), row, written);
            }
        }
    }

    /** Where a line across at {@code at} meets an outline, from west to east. */
    private double[] met(final double[] across, final double[] along, final double at) {
        final double[] met = new double[across.length];
        int many = 0;
        for (int one = 0; one < across.length; one++) {
            final int next = (one + 1) % across.length;
            if (along[one] <= at != along[next] <= at) {
                met[many++] = across[one] + (at - along[one]) / (along[next] - along[one]) * (across[next]
                        - across[one]);
            }
        }
        final double[] sorted = Arrays.copyOf(met, many);
        Arrays.sort(sorted);
        return sorted;
    }
}
