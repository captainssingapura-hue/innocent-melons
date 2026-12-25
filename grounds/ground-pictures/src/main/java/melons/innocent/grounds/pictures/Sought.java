package melons.innocent.grounds.pictures;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * Open ground searched from some spots, a step at a time, the way a skier can go from them or, the other way about,
 * the way one could have come to them: from an open tile to a next one that is open and no higher than the lowest
 * the way there has been, give or take a little, the land's heights being coarser than a tile; and never below a
 * level said, since whoever is lower than where they are going on skis does not get there. Searched upward it is the
 * same with higher for lower. A step may cross a little ground that is not open, a shadow or a bare patch across a
 * run, to the open ground beyond. What is reached is given wave by wave, each a step further than the one before.
 *
 * @param open  the open ground
 * @param land  how high the land is so far east and north, in metres
 * @param down  whether it is searched downward
 * @param slack how far against its way a step may go, in metres
 * @param stops the level it is not searched beyond: below it going down, above it going up
 * @param gaps  how far a step may reach across ground that is not open, in metres
 */
public record Sought(Open open, DoubleBinaryOperator land, boolean down, double slack, double stops, double gaps) {

    /** How far from a spot the search may begin, there being no open tile at the spot itself, in metres. */
    private static final double BEGINS = 40;

    /** The tiles reached from {@code spots}, each so far east and north: wave by wave, a tile by its number. */
    public List<int[]> waves(final List<double[]> spots) {
        final int all = open.columns() * open.rows();
        final double[] high = new double[all];
        Arrays.fill(high, Double.NaN);
        final double[] least = new double[all];
        final boolean[] reached = new boolean[all];
        final int far = Math.max(1, (int) Math.round(gaps / open.side()));
        final int wide = 2 * far + 1;
        List<Integer> wave = new ArrayList<>();
        for (final double[] spot : spots) {
            final int begun = begun(spot[0], spot[1]);
            if (begun >= 0 && !reached[begun]) {
                reached[begun] = true;
                least[begun] = high(high, begun);
                wave.add(begun);
            }
        }
        final List<int[]> waves = new ArrayList<>();
        while (!wave.isEmpty()) {
            waves.add(wave.stream().mapToInt(Integer::intValue).toArray());
            final List<Integer> next = new ArrayList<>();
            for (final int tile : wave) {
                for (int way = 0; way < wide * wide; way++) {
                    final int column = tile % open.columns() + way % wide - far;
                    final int row = tile / open.columns() + way / wide - far;
                    if (!open.tile(column, row) || reached[row * open.columns() + column]) {
                        continue;
                    }
                    final int to = row * open.columns() + column;
                    final double there = high(high, to);
                    final boolean on = down ? there <= least[tile] + slack && there >= stops
                            : there >= least[tile] - slack && there <= stops;
                    if (on) {
                        reached[to] = true;
                        least[to] = down ? Math.min(least[tile], there) : Math.max(least[tile], there);
                        next.add(to);
                    }
                }
            }
            wave = next;
        }
        return waves;
    }

    private double high(final double[] high, final int tile) {
        if (Double.isNaN(high[tile])) {
            high[tile] = land.applyAsDouble(open.west() + (tile % open.columns() + 0.5) * open.side(), open.south()
                    + (tile / open.columns() + 0.5) * open.side());
        }
        return high[tile];
    }

    /** The open tile nearest a spot, within reach of it; less than nothing if there is none. */
    private int begun(final double east, final double north) {
        final int column = (int) Math.floor((east - open.west()) / open.side());
        final int row = (int) Math.floor((north - open.south()) / open.side());
        final int reach = (int) Math.ceil(BEGINS / open.side());
        int best = -1;
        double nearest = Double.MAX_VALUE;
        for (int z = row - reach; z <= row + reach; z++) {
            for (int x = column - reach; x <= column + reach; x++) {
                final double away = Math.hypot(x - column, z - row);
                if (open.tile(x, z) && away < nearest) {
                    nearest = away;
                    best = z * open.columns() + x;
                }
            }
        }
        return best;
    }
}
