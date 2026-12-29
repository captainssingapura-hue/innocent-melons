package melons.innocent.grounds.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The blocks a land's picture is made of, from its largest down to its tiles, each knowing the four it opens into.
 *
 * @param land   the land
 * @param nearer how many times nearer than it is everything is taken to be
 */
record Blocks(Stacked land, double nearer) {

    /** The largest that fit the land a whole number of times each way, and all they open into. */
    List<Block> largest() {
        int times = 1;
        while (whole(land.stack().across(), 2 * times) && whole(land.stack().along(), 2 * times)) {
            times *= 2;
        }
        return new ArrayList<>(all(times).values());
    }

    private boolean whole(final int tiles, final int times) {
        return tiles % times == 0;
    }

    /** Every block {@code times} as large as a tile, by its column and row, each with the blocks it opens into. */
    private Map<Long, Block> all(final int times) {
        final Stack stack = land.blocks(times);
        final double size = land.relief().tile() * times;
        final Map<Long, Block> smaller = times > 1 ? all(times / 2) : Map.of();
        final Map<Long, Block> all = new HashMap<>();
        for (final TileAt at : stack.tiles()) {
            final Spot corner = stack.corner(at);
            final Block block = all.computeIfAbsent(key(at.column(), at.row()), key -> {
                final Block one = new Block(times, corner.across(), corner.along(), size, nearer);
                for (int child = 0; child < 4 && times > 1; child++) {
                    one.children().add(smaller.get(key(2 * at.column() + child % 2, 2 * at.row() + child / 2)));
                }
                return one;
            });
            block.layers().add(at);
        }
        return all;
    }

    private long key(final int column, final int row) {
        return (long) column << 32 | row;
    }
}
