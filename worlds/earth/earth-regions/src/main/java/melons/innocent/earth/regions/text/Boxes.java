package melons.innocent.earth.regions.text;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.regions.Cells;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/** Where each region of a study lies, found by going once over all the cells. */
final class Boxes {

    private static final double KM = Math.toRadians(1.0 / Cells.TO_A_DEGREE) * Spot.RADIUS_KM;

    private final List<Box> boxes = new ArrayList<>();

    /** Those of so many {@code regions}. */
    Boxes(final Cells cells, final int regions) {
        final int[][] first = new int[2][regions];
        final int[][] last = new int[2][regions];
        final int[] many = new int[regions];
        final double[] km2 = new double[regions];
        for (int row = 0; row < cells.rows(); row++) {
            final double large = KM * KM * Math.cos(Math.toRadians((cells.north() - row - 0.5) / Cells.TO_A_DEGREE));
            for (int column = 0; column < cells.columns(); column++) {
                final int region = cells.whose(row, column) - 1;
                if (region >= 0) {
                    first[0][region] = many[region] == 0 ? row : first[0][region];
                    first[1][region] = many[region] == 0 ? column : Math.min(first[1][region], column);
                    last[0][region] = row;
                    last[1][region] = Math.max(last[1][region], column);
                    many[region]++;
                    km2[region] += large;
                }
            }
        }
        IntStream.range(0, regions).mapToObj(one -> new Box(first[0][one], first[1][one], last[0][one] + 1,
                last[1][one] + 1, many[one], km2[one])).forEach(boxes::add);
    }

    /** That of the region of that number. */
    Box of(final int region) {
        return boxes.get(region);
    }
}
