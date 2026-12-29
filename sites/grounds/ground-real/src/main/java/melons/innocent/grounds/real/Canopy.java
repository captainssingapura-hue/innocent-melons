package melons.innocent.grounds.real;

import java.util.OptionalDouble;
import java.util.stream.IntStream;

/**
 * How high the trees of a place are, at points some 16 m apart: as tall as is known or supposed of them
 * ({@link Tallness}) where the land-cover map has trees, and nothing anywhere else. Between the points it is the four
 * round a spot weighed by how near each is, so a wood's edge comes down over one of them.
 *
 * <p>And it says what of the trees is in the heights the satellite measured. Those are of whatever stood highest to its
 * eye, and in a wood that is somewhere among the crowns: so the ground there is lower than they say. How much lower
 * the place's own heights tell, by the step they take at the edges of its woods ({@link WoodsEdges}): next to nothing
 * on Mount Tai's plain, where the woods are thin and in rows, and near half of the trees' height in the close woods of
 * England. On steep ground it is more than a third everywhere, which was had from Mount Tai. They are rough figures.
 */
final class Canopy {

    /** How far apart its points are, in centimetres: half as far as the land's own. */
    private static final double APART = 1_562.5;
    /** How far to each side of a point the map is looked at, in metres. */
    private static final double ASIDE = 3.9;
    /**
     * What share of the trees' height is in the measured heights: on level ground at least, and at most by what is had
     * there; on steep ground; and from how many degrees on it is that.
     */
    private static final double LEVEL = 0.04;
    private static final double HALF = 0.5;
    private static final double STEEP = 0.38;
    private static final double DEGREES = 29.565;

    private final Place place;
    private final LandCover cover;
    private final Tallness tallness;
    private final int columns;
    private final int rows;
    private final float[] over;

    Canopy(final Place place, final LandCover cover, final Tallness tallness) {
        this.place = place;
        this.cover = cover;
        this.tallness = tallness;
        this.columns = (int) Math.round(place.wide() * 100 / APART) + 1;
        this.rows = (int) Math.round(place.deep() * 100 / APART) + 1;
        this.over = new float[columns * rows];
        IntStream.range(0, over.length).parallel().forEach(point -> over[point] = (float) (100 * tall((point % columns
                * APART) / 100 - place.wide() / 2, (point / columns * APART) / 100 - place.deep() / 2)));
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

    /** How high over the ground the trees reach about a spot, in centimetres. */
    double over(final double across, final double along) {
        final double x = Math.clamp((across + place.wide() * 50) / APART, 0, columns - 1);
        final double z = Math.clamp((along + place.deep() * 50) / APART, 0, rows - 1);
        final int column = Math.min((int) x, columns - 2);
        final int row = Math.min((int) z, rows - 2);
        final double fx = x - column;
        final double fz = z - row;
        final int at = row * columns + column;
        return (1 - fz) * ((1 - fx) * over[at] + fx * over[at + 1]) + fz * ((1 - fx) * over[at + columns] + fx * over[at
                + columns + 1]);
    }

    /**
     * How high a tree is that stands at a spot, in centimetres: as the wood is that was measured there; or, by a rule,
     * as tall as that has a tree so high up, though it stand alone or at a wood's edge.
     */
    double tree(final double across, final double along) {
        return tallness.measured() ? over(across, along) : 100 * tallness.metres(across / 100, along / 100).orElse(0);
    }

    /**
     * The ground under measured heights, in metres: {@code measured} at points {@code apart} centimetres each way,
     * {@code wide} of them to a row, less what is in each of the trees about it; as measured, where how tall those are
     * was not measured too.
     */
    float[] ground(final float[] measured, final int wide, final double apart) {
        if (!tallness.measured()) {
            return measured;
        }
        final int deep = measured.length / wide;
        final float[] trees = new float[measured.length];
        IntStream.range(0, trees.length).parallel().forEach(point -> trees[point] = (float) (about(point % wide * apart
                - place.wide() * 50, point / wide * apart - place.deep() * 50) / 100));
        final double level = Math.clamp(new WoodsEdges(measured, trees, wide, apart / 100).share().orElse(LEVEL), LEVEL,
                HALF);
        final float[] ground = new float[measured.length];
        for (int point = 0; point < measured.length; point++) {
            final int column = point % wide;
            final int row = point / wide;
            final double eastward = measured[row * wide + Math.min(column + 1, wide - 1)] - measured[row * wide + Math
                    .max(column - 1, 0)];
            final double northward = measured[Math.min(row + 1, deep - 1) * wide + column] - measured[Math.max(row - 1,
                    0) * wide + column];
            final double steep = Math.toDegrees(Math.atan(Math.hypot(eastward, northward) * 100 / (2 * apart)));
            ground[point] = (float) (measured[point] - (level + Math.max(0, STEEP - level) * Math.min(1, steep
                    / DEGREES)) * trees[point]);
        }
        return ground;
    }

    /** How high the trees are over as much ground as one measured height is of, on the mean, in centimetres. */
    private double about(final double across, final double along) {
        double sum = 0;
        for (int side = 0; side < 9; side++) {
            sum += over(across + (side % 3 - 1) * APART, along + (side / 3 - 1) * APART);
        }
        return sum / 9;
    }
}
