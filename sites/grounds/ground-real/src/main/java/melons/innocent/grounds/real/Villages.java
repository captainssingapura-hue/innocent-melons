package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Cover;
import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.building.mocks.Housing;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Housed;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
record Villages(Place place, CoverGrid cover) {

    /** How large a square of the map is, in metres, and how many of a plot's four must be built on. */
    private static final double APART = 10;
    private static final int ENOUGH = 2;
    /** How far a house's ground may fall across it, in centimetres, before nothing is put there. */
    private static final double FALLS = 450;
    private static final double ACROSS = 500;

    /** The houses, each where {@code high} says the land is. */
    List<Housed> houses(final DoubleBinaryOperator high) {
        return houses(0, columns() - 1, 0, rows() - 1, high);
    }

    /** Those whose middles are within {@code reach} of a spot, across or along, in centimetres: the same ones. */
    List<Housed> houses(final double across, final double along, final double reach, final DoubleBinaryOperator high) {
        return houses(plot(across - reach, place.wide()) - 1, plot(across + reach, place.wide()) + 1,
                plot(along - reach, place.deep()) - 1, plot(along + reach, place.deep()) + 1, high).stream()
                .filter(house -> Math.abs(house.foot().across() - across) <= reach && Math.abs(house.foot().along()
                        - along) <= reach).toList();
    }

    private int columns() {
        return (int) (place.wide() / (2 * APART));
    }

    private int rows() {
        return (int) (place.deep() / (2 * APART));
    }

    /** Which plot a spot so far from the middle is in, of a place so many metres through. */
    private int plot(final double far, final double through) {
        return (int) Math.floor((far / 100 + through / 2) / (2 * APART));
    }

    /** The houses of the plots of some columns and rows, as many of them as the place has. */
    private List<Housed> houses(final int west, final int east, final int south, final int north,
                                final DoubleBinaryOperator high) {
        final List<Housed> houses = new ArrayList<>();
        final boolean had = cover.known();
        for (int row = Math.max(0, south); had && row <= Math.min(rows() - 1, north); row++) {
            for (int column = Math.max(0, west); column <= Math.min(columns() - 1, east); column++) {
                house(column, row, high).ifPresent(houses::add);
            }
        }
        return houses;
    }

    /** The house of one plot, where enough of it is built on and the land there is level enough. */
    private Optional<Housed> house(final int column, final int row, final DoubleBinaryOperator high) {
        final List<double[]> built = new ArrayList<>();
        for (int square = 0; square < 4; square++) {
            final double east = (2 * column + square % 2 + 0.5) * APART - place.wide() / 2;
            final double north = (2 * row + square / 2 + 0.5) * APART - place.deep() / 2;
            if (cover.at(place.north(north), place.east(east)) == Cover.BUILT) {
                built.add(new double[] {east, north});
            }
        }
        if (built.size() < ENOUGH) {
            return Optional.empty();
        }
        final Housing[] houses = Housing.values();
        final long chance = chance(column, row);
        final double[] on = built.get((int) (chance % built.size()));
        final double across = (on[0] + share(chance, 8) * 3 - 1.5) * 100;
        final double along = (on[1] + share(chance, 16) * 3 - 1.5) * 100;
        return level(high, across, along) ? Optional.of(new Housed(new Spot(across, high.applyAsDouble(across, along),
                along), (share(chance, 24) < 0.5 ? 0 : 90) + share(chance, 32) * 30 - 15, 0.85 + share(chance, 40)
                        * 0.3, houses[(int) ((chance >>> 48) % houses.length)])) : Optional.empty();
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
