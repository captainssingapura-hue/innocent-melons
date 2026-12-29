package melons.innocent.earth.climates;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.regions.Cells;
import melons.innocent.earth.regions.OnLand;
import melons.innocent.earth.studies.Region;

import java.util.stream.IntStream;

/**
 * The regions of a study measured, as they lie on the land.
 *
 * @param land   the study there
 * @param relief how high the Earth is
 */
record Measured(OnLand land, Relief relief) {

    /** About how many cells of a region are asked how high they are. */
    private static final int ASKED = 20_000;
    /** What part of a region is lower than how high its lower ground is said to be. */
    private static final double LOWER = 0.25;

    /** How far {@code region} reaches, and how high it lies. */
    Reaches of(final Region region) {
        final byte number = (byte) (land.study().regions().indexOf(region) + 1);
        final byte[] of = land.cells().of();
        final int[] its = IntStream.range(0, of.length).filter(cell -> of[cell] == number).toArray();
        final int every = Math.max(1, its.length / ASKED);
        final double[] highs = IntStream.range(0, (its.length + every - 1) / every).mapToDouble(one -> high(its[one
                * every])).sorted().toArray();
        return new Reaches(north(its[0]), north(its[its.length - 1]), highs[(int) (highs.length * LOWER)]);
    }

    private double north(final int cell) {
        final Cells cells = land.cells();
        return (cells.north() - cell / cells.columns() - 0.5) / Cells.TO_A_DEGREE;
    }

    private double high(final int cell) {
        final Cells cells = land.cells();
        return relief.metres(north(cell), (cells.west() + cell % cells.columns() + 0.5) / Cells.TO_A_DEGREE, 1.0
                / Cells.TO_A_DEGREE);
    }
}
