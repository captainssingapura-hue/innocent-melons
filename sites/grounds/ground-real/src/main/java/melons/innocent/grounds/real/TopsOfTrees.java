package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Cover;
import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.Points;
import melons.innocent.grounds.leaves.TreeTops;

import java.util.OptionalDouble;
import java.util.stream.IntStream;

/**
 * How high the trees of a place are, at points some 16 m apart: as tall as is known or supposed of them
 * ({@link Tallness}) where the land-cover map has trees, and nothing anywhere else.
 */
record TopsOfTrees(Place place, CoverGrid cover, Tallness tallness) {

    /** How far apart its points are, in centimetres: half as far as the land's own. */
    static final double APART = 1_562.5;
    /** How far to each side of a point the map is looked at, in metres. */
    private static final double ASIDE = 3.9;

    TreeTops tops() {
        final int columns = (int) Math.round(place.wide() * 100 / APART) + 1;
        final int rows = (int) Math.round(place.deep() * 100 / APART) + 1;
        final float[] over = new float[columns * rows];
        IntStream.range(0, over.length).parallel().forEach(point -> over[point] = (float) (100 * tall((point % columns
                * APART) / 100 - place.wide() / 2, (point / columns * APART) / 100 - place.deep() / 2)));
        return new TreeTops(new Points(-place.wide() * 50, -place.deep() * 50, APART, columns, rows),
                new Figures(over));
    }

    /** How high the trees about a point are on the mean, in metres, ground with none being nothing high. */
    private double tall(final double east, final double north) {
        double sum = 0;
        int known = 0;
        for (int side = 0; side < 4; side++) {
            final double up = north + (side / 2 * 2 - 1) * ASIDE;
            final double by = east + (side % 2 * 2 - 1) * ASIDE;
            final Cover there = cover.at(place.north(up), place.east(by));
            final OptionalDouble metres = there == Cover.TREES || there == Cover.MANGROVE ? tallness.metres(by, up)
                    : OptionalDouble.of(0);
            sum += metres.orElse(0);
            known += metres.isPresent() ? 1 : 0;
        }
        return known == 0 ? 0 : sum / known;
    }
}
