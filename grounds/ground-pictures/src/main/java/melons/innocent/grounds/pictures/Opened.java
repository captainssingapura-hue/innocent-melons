package melons.innocent.grounds.pictures;

import java.util.stream.IntStream;

/**
 * The open ground of a whole oblong found from what is seen of it from above in winter: a tile is open where no more
 * of it than so much is trees and as much of it as is asked is snow, bare woods on bare ground being as smooth from
 * above as a field is. Odd tiles are then put right by their neighbours, a tile being as most of the nine about it
 * are. The land's height is not asked, open ground on a slope being open as any.
 *
 * @param seen   the ground as it is seen
 * @param side   how long a tile's side is, in metres
 * @param wooded how much of a tile may be trees before it is taken for wood, of one
 * @param snow   what is taken for snow
 * @param snowy  how much of an open tile is snow at least, of one
 */
public record Opened(Seen seen, double side, double wooded, Snow snow, double snowy) {

    /** Tiles of 2.5 m, wooded where over half is trees, open where half is snow no darker than 120. */
    public Opened(final Seen seen) {
        this(seen, 2.5, 0.5, new Snow(120, 45), 0.5);
    }

    /** The open ground between the edges said, each so far east or north of the place's middle, in metres. */
    public Open over(final double west, final double south, final double east, final double north) {
        final int columns = (int) Math.ceil((east - west) / side);
        final int rows = (int) Math.ceil((north - south) / side);
        // the ground's colour is read once, a spot every half metre, and the tiles then judged from that
        final int each = (int) Math.round(side / Trees.SPOT);
        final int across = columns * each;
        final int along = rows * each;
        final int[] colour = new int[across * along];
        IntStream.range(0, along).parallel().forEach(row -> {
            for (int column = 0; column < across; column++) {
                colour[row * across + column] = seen.colour(west + (column + 0.5) * Trees.SPOT, south + (row + 0.5)
                        * Trees.SPOT);
            }
        });
        final Seen read = (x, y) -> {
            final int column = (int) Math.floor((x - west) / Trees.SPOT);
            final int row = (int) Math.floor((y - south) / Trees.SPOT);
            return column < 0 || row < 0 || column >= across || row >= along ? -1 : colour[row * across + column];
        };
        final Trees trees = new Trees(read);
        final boolean[] first = new boolean[columns * rows];
        IntStream.range(0, rows).parallel().forEach(row -> {
            for (int column = 0; column < columns; column++) {
                int white = 0;
                for (int at = 0; at < each * each; at++) {
                    final int spot = colour[(row * each + at / each) * across + column * each + at % each];
                    white += spot >= 0 && snow.is(spot) ? 1 : 0;
                }
                first[row * columns + column] = white >= snowy * each * each && trees.share(west + column * side,
                        south + row * side, side) <= wooded;
            }
        });
        final boolean[] open = new boolean[columns * rows];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int about = 0;
                for (int at = 0; at < 9; at++) {
                    final int x = column + at % 3 - 1;
                    final int y = row + at / 3 - 1;
                    about += x >= 0 && y >= 0 && x < columns && y < rows && first[y * columns + x] ? 1 : 0;
                }
                open[row * columns + column] = about >= 5;
            }
        }
        return new Open(west, south, side, columns, rows, open);
    }
}
