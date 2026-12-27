package melons.innocent.earth.heights;

import java.util.ArrayList;
import java.util.List;

/**
 * The grids in an HDF5 file, by name.
 *
 * @param file the file
 */
record Grids(Hdf file) {

    private static final int EXTENT = 1;
    private static final int TYPE = 3;
    private static final int LAYOUT = 8;
    private static final int PACKING = 11;

    private static final int IN_BLOCKS = 2;
    private static final int FLOATING = 1;
    private static final int DEFLATED = 1;
    private static final int SHUFFLED = 2;
    /** A tree's node's own bytes, before what is under it. */
    private static final int NODE = 24;

    /** The one called so; a row of numbers is a grid of one row. */
    Blocks named(final String name) {
        final List<Hdf.Message> header = file.named(name);
        final Bytes bytes = file.bytes();
        final long extent = said(header, EXTENT, name);
        final long layout = said(header, LAYOUT, name);
        final long type = said(header, TYPE, name);
        final int ways = bytes.one(extent + 1);
        read(bytes.one(extent) == 2 && (ways == 1 || ways == 2), name, "is of " + ways + " ways");
        read(bytes.one(layout) == 3 && bytes.one(layout + 1) == IN_BLOCKS && bytes.one(layout + 2) == ways + 1, name,
                "is not in blocks");
        read((bytes.one(type) & 15) == FLOATING && (bytes.one(type + 1) & 1) == 0, name, "is of other numbers");
        packing(said(header, PACKING, name), name);
        final int last = ways - 1;
        final List<Blocks.Block> all = new ArrayList<>();
        blocks(bytes.eight(layout + 3), ways, all);
        return new Blocks(bytes, last == 0 ? 1 : Math.toIntExact(bytes.eight(extent + 4)), Math.toIntExact(bytes
                .eight(extent + 4 + 8L * last)), last == 0 ? 1 : bytes.four(layout + 11), bytes.four(layout + 11
                + 4L * last), bytes.four(type + 4), all);
    }

    private void read(final boolean known, final String name, final String how) {
        if (!known) {
            throw new IllegalStateException("a grid not read here: " + name + " " + how);
        }
    }

    private long said(final List<Hdf.Message> header, final int kind, final String name) {
        return header.stream().filter(message -> message.kind() == kind).findFirst().orElseThrow(() ->
                new IllegalStateException("a grid of which not all is said: " + name + " lacks " + kind)).at();
    }

    /** That its blocks are shuffled and then deflated, and nothing else. */
    private void packing(final long at, final String name) {
        final Bytes bytes = file.bytes();
        final int second = 2 + 6 + 4 * bytes.two(at + 6);
        read(bytes.one(at) == 2 && bytes.one(at + 1) == 2 && bytes.two(at + 2) == SHUFFLED && bytes.two(at + second)
                == DEFLATED, name, "is packed otherwise");
    }

    /** The blocks under a node of the tree they are found by. */
    private void blocks(final long node, final int ways, final List<Blocks.Block> all) {
        final Bytes bytes = file.bytes();
        bytes.expect(node, "TREE");
        final int level = bytes.one(node + 5);
        final int key = 8 + 8 * (ways + 1);
        for (int one = 0; one < bytes.two(node + 6); one++) {
            final long at = node + NODE + (long) one * (key + 8);
            final long under = bytes.eight(at + key);
            if (level > 0) {
                blocks(under, ways, all);
            } else {
                final int column = Math.toIntExact(bytes.eight(at + 8 + 8L * (ways - 1)));
                all.add(new Blocks.Block(ways == 1 ? 0 : Math.toIntExact(bytes.eight(at + 8)), column, under, bytes
                        .four(at)));
            }
        }
    }
}
