package melons.innocent.earth.heights;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.stream.IntStream;

/**
 * Heights in steps, made out of a published file whose grid is of the whole Earth, each number the height of its cell.
 *
 * @param published the file
 * @param steps     how many steps to make
 */
record Made(Path published, int steps) {

    /** What the grids are called in it: the heights, and how far north each of their rows is. */
    private static final String HEIGHTS = "z";
    private static final String NORTH = "lat";

    /** They made in {@code file}, which is there only once all of them are. */
    void in(final Path file) throws IOException {
        final Path begun = file.resolveSibling(file.getFileName() + ".begun");
        try (Arena open = Arena.ofShared()) {
            final Grids grids = new Grids(new Hdf(new Opened(published).bytes(open)));
            final Blocks heights = grids.named(HEIGHTS);
            final Steps made = new Steps(room(begun, new Steps.Size(heights.wide(), steps).bytes(), open), heights
                    .wide(), steps);
            finest(heights, fromSouth(grids.named(NORTH)), made);
            for (int step = 1; step < steps; step++) {
                final int one = step;
                IntStream.range(0, made.rows(step)).parallel().forEach(row -> made.evened(one, row));
            }
            made.all().force();
        }
        Files.move(begun, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private MemorySegment room(final Path file, final long bytes, final Arena open) throws IOException {
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE, StandardOpenOption.READ,
                StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
            return channel.map(FileChannel.MapMode.READ_WRITE, 0, bytes, open);
        }
    }

    /** Whether the rows go from the south to the north. */
    private boolean fromSouth(final Blocks north) {
        final double[] rows = north.numbers(north.all().getFirst());
        return rows[1] > rows[0];
    }

    private void finest(final Blocks heights, final boolean fromSouth, final Steps made) {
        if (heights.wide() != 2 * heights.high()) {
            throw new IllegalStateException("not a grid of the whole Earth: " + heights.wide() + " x "
                    + heights.high());
        }
        heights.all().parallelStream().forEach(block -> {
            final double[] numbers = heights.numbers(block);
            for (int down = 0; down < Math.min(heights.down(), heights.high() - block.row()); down++) {
                final int row = block.row() + down;
                for (int across = 0; across < Math.min(heights.across(), heights.wide() - block.column()); across++) {
                    made.set(0, fromSouth ? heights.high() - 1 - row : row, block.column() + across, numbers[down
                            * heights.across() + across]);
                }
            }
        });
    }
}
