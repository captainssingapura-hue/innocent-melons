package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Hollows;
import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.BitSet;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * The land round a study, in cells a minute of latitude and longitude each way, by rows from the north-west: whatever
 * is worked out of it is worked out cell by cell.
 *
 * @param north   how far north its northern edge is
 * @param west    how far east its western edge is
 * @param rows    how many rows it has
 * @param columns how many columns
 * @param metres  how high each cell is over the sea
 * @param sea     which cells are the sea, or the water of a hollow lower than it
 */
record Ground(double north, double west, int rows, int columns, float[] metres, BitSet sea) {

    /** How many cells a degree has. */
    static final int TO_A_DEGREE = 60;
    /** How many kilometres a cell is from north to south. */
    static final double KM = Math.toRadians(1.0 / TO_A_DEGREE) * Spot.RADIUS_KM;

    private static final double ROUND = 1.5;

    /** That round {@code study}, its borders and the islands they do not go round, as high as {@code relief} says. */
    Ground(final Study study, final Relief relief) {
        this(relief, Stream.concat(study.borders().stream().flatMap(border -> border.line().stream()), study.regions()
                .stream().flatMap(region -> region.seeds().stream())).toList());
    }

    private Ground(final Relief relief, final List<Spot> spots) {
        this(relief, Math.ceil(spots.stream().mapToDouble(Spot::north).max().orElseThrow() + ROUND), Math.floor(spots
                .stream().mapToDouble(Spot::east).min().orElseThrow() - ROUND), spots);
    }

    private Ground(final Relief relief, final double north, final double west, final List<Spot> spots) {
        this(north, west, (int) Math.ceil(north - spots.stream().mapToDouble(Spot::north).min().orElseThrow() + ROUND)
                * TO_A_DEGREE, (int) Math.ceil(spots.stream().mapToDouble(Spot::east).max().orElseThrow() + ROUND
                - west) * TO_A_DEGREE, relief);
    }

    /** That of so many rows and columns, as high as {@code relief} says. */
    Ground(final double north, final double west, final int rows, final int columns, final Relief relief) {
        this(north, west, rows, columns, new float[rows * columns], new BitSet());
        final double cell = 1.0 / TO_A_DEGREE;
        IntStream.range(0, rows).parallel().forEach(row -> {
            for (int column = 0; column < columns; column++) {
                metres[row * columns + column] = (float) relief.metres(north - (row + 0.5) * cell, west + (column
                        + 0.5) * cell, cell);
            }
        });
        final Hollows hollows = new Hollows();
        final float[] over = new float[metres.length];
        for (int one = 0; one < over.length; one++) {
            final Spot spot = spot(one);
            over[one] = (float) hollows.over(spot.north(), spot.east(), metres[one]);
            sea.set(one, hollows.water(spot.north(), spot.east(), metres[one]));
        }
        sea.or(new Sea(rows, columns, over).cells());
    }

    /** How many cells there are. */
    int cells() {
        return rows * columns;
    }

    /** The middle of a cell. */
    Spot spot(final int cell) {
        return new Spot(north - (cell / columns + 0.5) / TO_A_DEGREE, west + (cell % columns + 0.5) / TO_A_DEGREE);
    }

    /** The cell a spot is in, or the nearest to it. */
    int cell(final Spot spot) {
        return Math.clamp((int) Math.floor((north - spot.north()) * TO_A_DEGREE), 0, rows - 1) * columns + Math.clamp(
                (int) Math.floor((spot.east() - west) * TO_A_DEGREE), 0, columns - 1);
    }

    /** The same spot said as it is here, where it is said from the other side of 180 degrees. */
    Spot said(final Spot spot) {
        return spot.east() < Math.min(0, west) ? new Spot(spot.north(), spot.east() + 360) : spot;
    }

    /** Whether a spot is in it. */
    boolean covers(final Spot spot) {
        return spot.north() < north && spot.north() > north - (double) rows / TO_A_DEGREE && spot.east() > west && spot
                .east() < west + (double) columns / TO_A_DEGREE;
    }

    /** The cell so many rows down and columns across from one, or -1 where that is outside. */
    int beside(final int cell, final int down, final int across) {
        final int row = cell / columns + down;
        final int column = cell % columns + across;
        return row < 0 || column < 0 || row >= rows || column >= columns ? -1 : row * columns + column;
    }

    /** Whether a cell is the sea. */
    boolean sea(final int cell) {
        return sea.get(cell);
    }

    /** The middle of the cell of the sea nearest to a spot, where there is one within so many kilometres. */
    Optional<Spot> sea(final Spot spot, final double kilometres) {
        final int from = cell(spot);
        final int down = (int) Math.ceil(kilometres / KM);
        final int across = (int) Math.ceil(down / narrow(from));
        return IntStream.rangeClosed(-down, down).flatMap(row -> IntStream.rangeClosed(-across, across).map(column ->
                beside(from, row, column))).filter(cell -> cell >= 0 && sea.get(cell)).mapToObj(this::spot).filter(
                sea -> sea.km(spot) <= kilometres).min(Comparator.comparingDouble(sea -> sea.km(spot)));
    }

    /** Whether a cell is at its edge. */
    boolean edge(final int cell) {
        final int row = cell / columns;
        final int column = cell % columns;
        return row == 0 || column == 0 || row == rows - 1 || column == columns - 1;
    }

    /** How much narrower a cell is, from west to east, than it is high. */
    double narrow(final int cell) {
        return Math.cos(Math.toRadians(spot(cell).north()));
    }
}
