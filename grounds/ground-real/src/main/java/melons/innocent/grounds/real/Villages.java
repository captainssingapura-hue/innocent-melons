package melons.innocent.grounds.real;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Housed;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * Where stand-in houses are put in a real place: the land-cover map says only that a 10 m square is built on, not
 * where a house is, so the place is taken in plots of four such squares and a plot with two or more built on gets one
 * house, in the middle of one of them, a little off it, turned and sized by chance. The chance is worked out from
 * where the plot is, so the same houses stand every time. Nothing is put where the land is too steep to build on.
 *
 * @param place the place
 * @param cover the land-cover map
 */
record Villages(Place place, LandCover cover) {

    /** How large a square of the map is, in metres, and how many of a plot's four must be built on. */
    private static final double APART = 10;
    private static final int ENOUGH = 2;
    /** How far a house's ground may fall across it, in centimetres, before nothing is put there. */
    private static final double FALLS = 450;
    private static final double ACROSS = 500;

    /** The houses, each where {@code high} says the land is. */
    List<Housed> houses(final DoubleBinaryOperator high) {
        final List<Housed> houses = new ArrayList<>();
        if (!cover.had(place.north(), place.east())) {
            return houses;
        }
        final int columns = (int) (place.wide() / (2 * APART));
        final int rows = (int) (place.deep() / (2 * APART));
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                final List<double[]> built = new ArrayList<>();
                for (int square = 0; square < 4; square++) {
                    final double east = (2 * column + square % 2 + 0.5) * APART - place.wide() / 2;
                    final double north = (2 * row + square / 2 + 0.5) * APART - place.deep() / 2;
                    if (cover.at(place.north(north), place.east(east)) == Cover.BUILT) {
                        built.add(new double[] {east, north});
                    }
                }
                if (built.size() >= ENOUGH) {
                    final long chance = chance(column, row);
                    final double[] on = built.get((int) (chance % built.size()));
                    final double across = (on[0] + share(chance, 8) * 3 - 1.5) * 100;
                    final double along = (on[1] + share(chance, 16) * 3 - 1.5) * 100;
                    if (level(high, across, along)) {
                        houses.add(new Housed(new Spot(across, high.applyAsDouble(across, along), along), (share(
                                chance, 24) < 0.5 ? 0 : 90) + share(chance, 32) * 30 - 15, 0.85 + share(chance, 40)
                                        * 0.3, (int) ((chance >>> 48) % Housed.SORTS)));
                    }
                }
            }
        }
        return houses;
    }

    /** Whether the land round a spot falls little enough to build on. */
    private boolean level(final DoubleBinaryOperator high, final double across, final double along) {
        double least = Double.MAX_VALUE;
        double most = -Double.MAX_VALUE;
        for (int corner = 0; corner < 4; corner++) {
            final double there = high.applyAsDouble(across + (corner % 2 == 0 ? -ACROSS : ACROSS), along + (corner
                    / 2 == 0 ? -ACROSS : ACROSS));
            least = Math.min(least, there);
            most = Math.max(most, there);
        }
        return most - least <= FALLS;
    }

    /** A number worked out from where a plot is, the same every time and unlike its neighbours'. */
    private long chance(final int column, final int row) {
        long mixed = column * 0x9E3779B97F4A7C15L ^ row * 0xC2B2AE3D27D4EB4FL;
        mixed = (mixed ^ mixed >>> 31) * 0xBF58476D1CE4E5B9L;
        mixed = (mixed ^ mixed >>> 29) * 0x94D049BB133111EBL;
        return (mixed ^ mixed >>> 32) & Long.MAX_VALUE;
    }

    /** Eight bits of a chance from so far up it, as a share of one. */
    private double share(final long chance, final int from) {
        return (chance >>> from & 0xFF) / 255.0;
    }
}
